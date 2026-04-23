package cm.ndicsonlabs.apg.common;

import ch.vorburger.exec.ManagedProcessException;
import ch.vorburger.mariadb4j.DB;
import ch.vorburger.mariadb4j.DBConfiguration;
import ch.vorburger.mariadb4j.DBConfigurationBuilder;
import ch.vorburger.mariadb4j.Util;

import java.io.File;


public class Database extends DB {
    private File baseDir;
    private File tmpDir;
    private File libDir;

    protected Database(DBConfiguration config) {
        super(config);
    }
    public static Database newDatabaseInstance(DBConfiguration config) throws ManagedProcessException {
        Database dat = new Database(config);
        dat.prepareDirectories();
        return dat;
    }
    public static Database newEmbeddedDB(DBConfiguration config) throws ManagedProcessException {
        Database db = new Database(config);
        db.prepareDirectories();
        db.unpackEmbeddedDb();
        db.install();
        return db;
    }
}
