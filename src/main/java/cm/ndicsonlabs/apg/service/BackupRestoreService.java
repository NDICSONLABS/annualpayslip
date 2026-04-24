package cm.ndicsonlabs.apg.service;


import ch.vorburger.exec.ManagedProcess;
import ch.vorburger.exec.ManagedProcessException;
import cm.ndicsonlabs.apg.common.Database;
import cm.ndicsonlabs.apg.common.EmbeddedMariaDBManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import static cm.ndicsonlabs.apg.common.Helpers.isSql;

@Service
public class BackupRestoreService {

    private final EmbeddedMariaDBManager embedded;

    @Autowired
    public BackupRestoreService(EmbeddedMariaDBManager embedded) {
        this.embedded = embedded;
    }

    public void createBackup(Path targetFile) throws Exception {
        if (isSql(targetFile)){
            doBackup(targetFile);
        }else {
            backupAsCompressed(targetFile);
        }
    }


    public void restoreBackup(Path targetFile) throws Exception {
        System.out.println("Restore target: "+targetFile);
        System.out.println("Is Sql target: "+isSql(targetFile));
        if (isSql(targetFile)){
            System.out.println("Is Sql target: "+targetFile);
            restore(targetFile);
        }else {
            restoreFromCompressed(targetFile);
        }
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

        prepAndBackup(host, port, user, pass, schema, dumpFile);
    }

    /**
     * Backs up the database and compresses it using GZIP.
     */
    public void backupAsCompressed(Path targetFile) throws Exception {
        Path tempSql = Files.createTempFile("backup_temp_", ".sql");
        try {
            // 1. Generate the SQL (Using your existing logic or mysqldump)
            generateSqlDump(tempSql);

            // 2. Compress to GZIP
            try (InputStream in = Files.newInputStream(tempSql);
                 OutputStream out = new GZIPOutputStream(Files.newOutputStream(targetFile))) {
                in.transferTo(out);
            }
        } finally {
            Files.deleteIfExists(tempSql);
        }
    }

    public void doBackup(Path targetFile){
        File dumpFile = new File(targetFile.toAbsolutePath().toString());
        String user = embedded.getUsername();
        String pass = embedded.getPassword();
        String schema = embedded.getSchema();// embedded.getJdbcUrl().replaceAll("(?s).*\\/([^\\?]+).*", "$1");
        System.out.println("Schema is: "+schema);
        doSQLDump(dumpFile, schema, user,pass);
    }
    public void doBackupRestore(Path targetFile){
        try {
            restoreBackup(targetFile);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void doSQLDump(File outputFile, String dbName, String user, String password){
        Database db = embedded.getDb();
        ManagedProcess bkupProcess;
        try {
            bkupProcess = db.dumpSQL(outputFile, dbName, user, password);
            bkupProcess.start();
            bkupProcess.waitForExit(); // wait for dump to finish
            System.out.println("Backup completed successfully.");
        } catch (IOException | ManagedProcessException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    // Placeholder for your existing mysqldump / fallback logic
    private void generateSqlDump(Path target) throws Exception {
        doBackup(target);
    }


    private void prepAndBackup(String host, int port, String user, String pass, String schema, String dumpFile) throws Exception {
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
//
//    /**
//     * Restores a SQL dump file by executing SQL statements against the configured DB.
//     * WARNING: this will run the SQL as-is; you may want to drop and recreate schema before restore.
//     *
//     * @param sqlFile path to SQL file
//     */
//    public void restore(Path sqlFile) throws Exception {
//        try (Connection c = DriverManager.getConnection(
//                embedded.getJdbcUrl(), embedded.getUsername(), embedded.getPassword())) {
//            // For simplicity reuse ScriptUtils-style execution
//            try (java.io.BufferedReader r = java.nio.file.Files.newBufferedReader(sqlFile)) {
//                StringBuilder sb = new StringBuilder();
//                String line;
//                try (Statement st = c.createStatement()) {
//                    while ((line = r.readLine()) != null) {
//                        line = line.trim();
//                        if (line.isEmpty() || line.startsWith("--") || line.startsWith("#")) continue;
//                        sb.append(line).append(' ');
//                        if (line.endsWith(";")) {
//                            String sql = sb.toString();
//                            st.execute(sql);
//                            sb.setLength(0);
//                        }
//                    }
//                }
//            }
//        }
//    }

    /**
     * Restores a SQL dump file with a fail-safe snapshot mechanism.
     * If the restore script fails halfway through, the database is restored
     * back to its state from precisely before this method was called.
     *
     * @param sqlFile path to the uploaded SQL file to restore
     */
    private void restore(Path sqlFile) throws Exception {
        // 1. Create a temporary snapshot of the current DB state
        Path snapshotFile = Files.createTempFile("apg_pre_restore_snapshot_", ".sql");

        try {
            // Take the backup to act as our "rollback" state
            backup(snapshotFile);
            System.out.println("finish with snapshot");

            // 2. Attempt to execute the new restore script
//            executeSqlScript(sqlFile);

            System.out.println("Attempt to execute the new restore script "+sqlFile);
            executeCleanRestore(sqlFile, embedded.getSchema());

        } catch (Exception e) {
            // 3. If the restore fails, attempt to roll back using the snapshot
            try {
                System.out.println("Restoration Attempt failed!");
//                executeSqlScript(snapshotFile);
                System.out.println("Restoring to original state!");
                executeCleanRestore(snapshotFile, embedded.getSchema());
                System.out.println("Restored! "+snapshotFile);
                // Throw a specific exception so the UI knows it failed but was safely rolled back
                throw new IllegalStateException("Restore failed due to an error, but the database was safely rolled back to its previous state. Cause: " + e.getMessage(), e);
            } catch (Exception rollbackException) {
                // Catastrophic failure: The original restore failed, AND our safety backup failed to restore.
                throw new IllegalStateException("CRITICAL ERROR: Restore failed, AND the rollback attempt also failed! The database may be in an inconsistent state. Original cause: " + e.getMessage(), rollbackException);
            }
        } finally {
            // 4. Always clean up the snapshot file from the server's disk
            Files.deleteIfExists(snapshotFile);
        }
    }

    public void restoreFromCompressed(Path compressedSqlFile) throws Exception {
        Path snapshotFile = Files.createTempFile("pre_restore_snapshot_", ".sql.gz");
        String schema = embedded.getSchema(); // Extract from JDBC URL if needed

        try {
            // 1. Safety Snapshot
            backupAsCompressed(snapshotFile);

            // 2. Decompress and Execute
            Path plainSql = Files.createTempFile("restore_temp_", ".sql");
            try {
                decompressGzip(compressedSqlFile, plainSql);
                executeCleanRestore(plainSql, schema);
            } finally {
                Files.deleteIfExists(plainSql);
            }

        } catch (Exception e) {
            // 3. Rollback from Snapshot
            try {
                Path rollbackSql = Files.createTempFile("rollback_temp_", ".sql");
                decompressGzip(snapshotFile, rollbackSql);
                executeCleanRestore(rollbackSql, schema);
                Files.deleteIfExists(rollbackSql);
                throw new IllegalStateException("Restore failed, but database was successfully rolled back.", e);
            } catch (Exception rollbackError) {
                throw new IllegalStateException("CRITICAL: Restore AND Rollback failed!", rollbackError);
            }
        } finally {
            Files.deleteIfExists(snapshotFile);
        }
    }

    private void executeCleanRestore(Path sqlFile, String schemaName) throws Exception {
        System.out.println("Restore params: "+sqlFile+" "+schemaName);
        try (Connection c = DriverManager.getConnection(embedded.getJdbcUrl(), embedded.getUsername(), embedded.getPassword())) {

            System.out.println("Connection established: "+sqlFile+" "+schemaName);
            try (Statement st = c.createStatement()) {
                st.execute("SET FOREIGN_KEY_CHECKS = 0");
                st.execute("DROP DATABASE IF EXISTS " + schemaName);
                st.execute("CREATE DATABASE " + schemaName);
                st.execute("USE " + schemaName);
            }catch (Exception e){
                e.printStackTrace();
                throw e;
            }

            // OPTIMIZATION: Use Spring's ScriptUtils for robust SQL execution
            // It handles delimiters, comments, and multi-line statements automatically
            ScriptUtils.executeSqlScript(c, new FileSystemResource(sqlFile));

            try (Statement st = c.createStatement()) {
                System.out.println("executing: "+sqlFile+" "+schemaName);
                st.execute("SET FOREIGN_KEY_CHECKS = 1");
                System.out.println("done: "+sqlFile+" "+schemaName);
            }catch (Exception e){
                e.printStackTrace();
                throw e;
            }
        }
    }

    private void decompressGzip(Path source, Path target) throws IOException {
        try (GZIPInputStream gis = new GZIPInputStream(Files.newInputStream(source));
             FileOutputStream fos = new FileOutputStream(target.toFile())) {
            gis.transferTo(fos);
        }
    }
    /**
     * Helper method to read and execute a SQL file line by line against the database.
     */
    private void executeSqlScript(Path sqlFile) throws Exception {
        try (Connection c = DriverManager.getConnection(
                embedded.getJdbcUrl(), embedded.getUsername(), embedded.getPassword());
             Statement st = c.createStatement();
             java.io.BufferedReader r = Files.newBufferedReader(sqlFile)) {

            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = r.readLine()) != null) {
                line = line.trim();
                // Skip empty lines and comments
                if (line.isEmpty() || line.startsWith("--") || line.startsWith("#") || line.startsWith("/*")) continue;

                sb.append(line).append(' ');

                // When we hit the end of a statement, execute it
                if (line.endsWith(";")) {
                    String sql = sb.toString();
                    st.execute(sql);
                    sb.setLength(0); // Clear the buffer for the next statement
                }
            }
        }
    }
}
