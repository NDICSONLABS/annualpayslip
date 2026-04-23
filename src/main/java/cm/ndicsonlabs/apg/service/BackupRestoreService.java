package cm.ndicsonlabs.apg.service;


import cm.ndicsonlabs.apg.common.EmbeddedMariaDBManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Instant;

@Service
public class BackupRestoreService {

    private final EmbeddedMariaDBManager embedded;

    @Autowired
    public BackupRestoreService(EmbeddedMariaDBManager embedded) {
        this.embedded = embedded;
    }

    /**
     * Creates a SQL dump of the configured schema using mysqldump if available.
     * Falls back to programmatic export via SELECT ... INTO OUTFILE for each table if mysqldump not found.
     *
     * @param targetFile file path to write the dump (SQL). Parent directories must exist.
     */
    public void backup(Path targetFile) throws Exception {
        // Try to execute mysqldump if available on PATH
        String dumpFile = targetFile.toAbsolutePath().toString();
        String host = "127.0.0.1";
        int port = embedded.getPort();
        String user = embedded.getUsername();
        String pass = embedded.getPassword();
        String schema = embedded.getJdbcUrl().replaceAll("(?s).*\\/([^\\?]+).*", "$1");

        ProcessBuilder pb = new ProcessBuilder("mysqldump",
                "-h", host,
                "-P", Integer.toString(port),
                "-u", user,
                "--password=" + pass,
                "--databases", schema,
                "--routines",
                "--events",
                "--single-transaction",
                "--set-gtid-purged=OFF"
        ).redirectOutput(new File(dumpFile));

        Process p;
        try {
            p = pb.start();
            int rc = p.waitFor();
            if (rc != 0) throw new IllegalStateException("mysqldump failed with exit code " + rc);
            return;
        } catch (Exception e) {
            // Fall through to simple SQL export fallback
        }

        // Fallback: simple export using SHOW CREATE TABLE + SELECT statements
        try (Connection c = DriverManager.getConnection(
                embedded.getJdbcUrl(), embedded.getUsername(), embedded.getPassword());
             Statement s = c.createStatement()) {

            try (java.io.PrintWriter out = new java.io.PrintWriter(dumpFile, "UTF-8")) {
                out.println("-- Backup generated at " + Instant.now());
                out.println("SET FOREIGN_KEY_CHECKS=0;");
                java.sql.ResultSet rs = s.executeQuery("SHOW TABLES");
                while (rs.next()) {
                    String table = rs.getString(1);
                    // create table
                    try (java.sql.ResultSet rc2 = s.executeQuery("SHOW CREATE TABLE `" + table + "`")) {
                        if (rc2.next()) {
                            out.println(rc2.getString(2) + ";\n");
                        }
                    }
                    // dump data
                    try (java.sql.ResultSet rc3 = s.executeQuery("SELECT * FROM `" + table + "`")) {
                        java.sql.ResultSetMetaData md = rc3.getMetaData();
                        int cols = md.getColumnCount();
                        while (rc3.next()) {
                            StringBuilder sb = new StringBuilder();
                            sb.append("INSERT INTO `").append(table).append("` VALUES (");
                            for (int i = 1; i <= cols; i++) {
                                Object v = rc3.getObject(i);
                                if (v == null) sb.append("NULL");
                                else {
                                    String escaped = v.toString().replace("'", "''");
                                    sb.append("'").append(escaped).append("'");
                                }
                                if (i < cols) sb.append(",");
                            }
                            sb.append(");");
                            out.println(sb.toString());
                        }
                        out.println();
                    }
                }
                out.println("SET FOREIGN_KEY_CHECKS=1;");
            }
        }
    }

    /**
     * Restores a SQL dump file by executing SQL statements against the configured DB.
     * WARNING: this will run the SQL as-is; you may want to drop and recreate schema before restore.
     *
     * @param sqlFile path to SQL file
     */
    public void restore(Path sqlFile) throws Exception {
        try (Connection c = DriverManager.getConnection(
                embedded.getJdbcUrl(), embedded.getUsername(), embedded.getPassword())) {
            // For simplicity reuse ScriptUtils-style execution
            try (java.io.BufferedReader r = java.nio.file.Files.newBufferedReader(sqlFile)) {
                StringBuilder sb = new StringBuilder();
                String line;
                try (Statement st = c.createStatement()) {
                    while ((line = r.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty() || line.startsWith("--") || line.startsWith("#")) continue;
                        sb.append(line).append(' ');
                        if (line.endsWith(";")) {
                            String sql = sb.toString();
                            st.execute(sql);
                            sb.setLength(0);
                        }
                    }
                }
            }
        }
    }
}
