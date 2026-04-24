package cm.ndicsonlabs.apg.common;

import java.nio.file.Path;

public class Helpers {

    public static boolean isSql(Path targetFile) {
        return getFileExtension(targetFile.toAbsolutePath().toString()).equals("sql");
    }
    private static String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf('.') == -1) {
            return ""; // No extension found
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }
}
