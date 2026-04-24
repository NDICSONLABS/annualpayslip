package cm.ndicsonlabs.apg.common;

public enum BackupFileType {
    SQL("SQL (.sql)"), ZIP("Compressed (.gz)");

    private final String discription;

    BackupFileType(String description) {
        this.discription = description;
    }

    @Override
    public String toString() {
        return discription;
    }


}
