package cm.ndicsonlabs.apg.common;

import ch.vorburger.mariadb4j.DBConfiguration;
import ch.vorburger.mariadb4j.DBConfigurationBuilder;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.context.SmartLifecycle;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import java.io.File;
import java.net.Socket;
import java.sql.*;
import java.util.Locale;

@Component
public class EmbeddedMariaDBManager implements SmartLifecycle, DisposableBean, ApplicationListener<ContextClosedEvent> {
    private Database db;
    private final DBConfiguration config;
    private final String jdbcUrl;
    private volatile boolean running = false;
    private final String initSqlLocation;
    private final boolean startIfAlreadyRunning;
    private final String schema;
    private final String exposedUsername;
    private final String exposedPassword;

//    private final MariaDB4jService mariaDB4jService;

    public EmbeddedMariaDBManager(
            @Value("${embedded.mariadb.port:3337}") int port,
            @Value("${embedded.mariadb.baseDir:./db/bin}") String baseDir,
            @Value("${embedded.mariadb.dataDir:./db/data}") String dataDir,
            @Value("${embedded.mariadb.rootUser:root}") String rootUser,
            @Value("${embedded.mariadb.rootPassword:root}") String rootPassword,
            @Value("${embedded.mariadb.schema:apgappdb}") String schema,
            @Value("${embedded.mariadb.url}") String dbUrl,
            @Value("${embedded.mariadb.init-sql:classpath:db/init.sql}") String initSqlLocation,
            @Value("${embedded.mariadb.start-if-already-running:false}") boolean startIfAlreadyRunning
    ) throws Exception {
        this.schema = schema;
        this.initSqlLocation = initSqlLocation;
        this.startIfAlreadyRunning = startIfAlreadyRunning;
        this.exposedUsername = rootUser;
        this.exposedPassword = rootPassword;

        DBConfigurationBuilder builder = DBConfigurationBuilder.newBuilder()
                .setPort(port)
                .setDataDir(dataDir)
                .setBaseDir(baseDir)// + File.separator + "work");
                .addArg("--user=root"); // Security & Args
        this.config = builder.build();

//        this.db = DB.newEmbeddedDB(config);

        if ( this.db != null || !new File(dataDir).exists() && !new File(baseDir).exists()) {
            this.db = Database.newEmbeddedDB(config);
        }else {
            db = Database.newDatabaseInstance(config);

        }

        this.jdbcUrl = dbUrl;

        // Register shutdown hook to be extra-safe
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { stop(); } catch (Exception ignored) {}
            // fallback: kill any lingering descendants if needed
            killDescendantProcesses();
        }, "embedded-mariadb-shutdown"));
    }

    @Override
    public void start() {
        if (running) return;
        try {
            if (isPortOpen(config.getPort())) {
                if (!startIfAlreadyRunning) {
                    // Assume existing server; verify connection works
                    if (!canConnectExistingServer()) {
                        throw new IllegalStateException("MariaDB port in use but no usable DB connection");
                    }
                    // Do not start embedded DB; still ensure schema exists & init if needed
                } else {
                    db.start();
                    waitForStartup();
                }
            } else {
                db.start();
                waitForStartup();
            }

            // Ensure schema exists
            ensureSchemaExists();

            // Run init SQL only if schema has no user tables
            if (isSchemaEmpty()) {
                runInitScriptIfPresent();
            }

            running = db != null;;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to start or configure MariaDB", e);
        }
    }

    private boolean isPortOpen(int port) {
        try (Socket s = new Socket("127.0.0.1", port)) {
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    private boolean canConnectExistingServer() {
        try (Connection c = DriverManager.getConnection(getJdbcUrl(),
                exposedUsername, exposedPassword)) {
            return true;
        } catch (SQLException e) {
            // Try without password (common for some mariaDB4j setups)
            try (Connection c2 = DriverManager.getConnection(
                    getJdbcUrl(),
                    "root", "")) {
                return true;
            } catch (SQLException ex) {
                return false;
            }
        }
    }

    private void waitForStartup() throws InterruptedException {
        int attempts = 0;
        int max = 40;
        while (attempts++ < max) {
            try (Connection ignored = DriverManager.getConnection(getJdbcUrl(),
                    exposedUsername, exposedPassword)) {
                return;
            } catch (SQLException e) {
                Thread.sleep(250);
            }
        }
        throw new IllegalStateException("MariaDB did not start in time");
    }

    private void ensureSchemaExists() throws SQLException {
        // Try connecting to mysql DB; attempt different credential permutations:
        try (Connection c = getAdminConnection()) {
            try (Statement st = c.createStatement()) {
                st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + quoteIdentifier(schema));
            }
        }
    }

    private Connection getAdminConnection() throws SQLException {
        // Try connecting as configured exposed credentials first (for external DB).
        try {
            return DriverManager.getConnection(getJdbcUrl(),
                    exposedUsername, exposedPassword);
        } catch (SQLException e) {
            // Fallback to mariaDB4j default root with empty password (useful when we started embedded)
            return DriverManager.getConnection(getJdbcUrl(),
                    "root", "");
        }
    }

    private boolean isSchemaEmpty() throws SQLException {
        try (Connection c = DriverManager.getConnection(getJdbcUrl(),
                exposedUsername, exposedPassword)) {
            DatabaseMetaData md = c.getMetaData();
            try (ResultSet rs = md.getTables(schema, null, "%", new String[]{"TABLE"})) {
                return !rs.next();
            }
        } catch (SQLException e) {
            // If cannot connect to schema yet, treat as empty
            return true;
        }
    }

    private void runInitScriptIfPresent() throws Exception {
        if (initSqlLocation == null || initSqlLocation.isBlank()) return;
        // Support only classpath: resource for simplicity
        if (initSqlLocation.toLowerCase(Locale.ROOT).startsWith("classpath:")) {
            String path = initSqlLocation.substring("classpath:".length());
            ClassPathResource r = new ClassPathResource(path);
            if (r.exists()) {
                try (Connection conn = DriverManager.getConnection(getJdbcUrl(),
                        exposedUsername, exposedPassword)) {
                    ScriptUtils.executeSqlScript(conn, r);
                }
            }
        }
    }

    private String quoteIdentifier(String id) {
        return "`" + id.replace("`", "``") + "`";
    }

    @Override
    public void stop() {
        if (!running) return;
        try {
            // only stop embedded instance if we actually started it
            if (db != null) {
                db.stop();                     // preferred graceful stop
            }
        } catch (Exception ignored) {
        } finally {
            running = false;
        }
        // fallback to force-kill any OS processes we started
        killDescendantProcesses();
    }

    @Override
    public boolean isRunning() { return running; }

    @Override
    public int getPhase() { return Integer.MAX_VALUE / 2; }

    @Override
    public boolean isAutoStartup() { return true; }

    @Override
    public void stop(Runnable callback) { stop(); callback.run(); }

    @PreDestroy
    @Override
    public void destroy() throws Exception {
        stop();
    }

    public String getJdbcUrl() { return jdbcUrl; }

    public String getUsername() { return exposedUsername; }

    public String getPassword() { return exposedPassword; }

    public int getPort() { return config.getPort(); }

    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        stop();
    }
    // Example: force-kill descendants of current JVM (use with caution).
    private void killDescendantProcesses() {
        try {
            ProcessHandle current = ProcessHandle.current();
            current.descendants().forEach(ph -> {
                try {
                    if (ph.isAlive()) {
                        ph.destroy(); // try graceful
                        if (ph.isAlive()) {
                            ph.destroyForcibly();
                        }
                    }
                } catch (Throwable ignore) {}
            });
        } catch (Throwable ignore) {}
    }

    public Database getDb() {
        return db;
    }

    public String getSchema() {
        return schema;
    }
}
