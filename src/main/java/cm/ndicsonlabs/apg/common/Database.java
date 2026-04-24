package cm.ndicsonlabs.apg.common;

import ch.vorburger.exec.ManagedProcessException;
import ch.vorburger.mariadb4j.DB;
import ch.vorburger.mariadb4j.DBConfiguration;


public class Database extends DB {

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
        try {
            Thread.sleep(25000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return db;
    }
}
