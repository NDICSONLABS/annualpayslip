package cm.ndicsonlabs.apg.common;

import java.math.RoundingMode;
import java.text.DecimalFormat;

public class CurrencyFormatter {
    private static final DecimalFormat DF = new DecimalFormat("#,##0 FCFA");
    static {
        DF.setRoundingMode(RoundingMode.HALF_UP);
        DF.setParseBigDecimal(true);
    }

    public static String formatString(String input) {
        if (input == null) return "0 FCFA";
        // Remove common non-digit characters except dot and minus (allow thousands separators)
        String cleaned = input.trim().replaceAll("[^0-9.\\-]", "");
        if (cleaned.isEmpty() || cleaned.equals(".") || cleaned.equals("-")) return "0 FCFA";
        try {
            // Prefer BigDecimal for accuracy with large/decimal values
            java.math.BigDecimal bd = new java.math.BigDecimal(cleaned);
            return DF.format(bd);
        } catch (NumberFormatException e) {
            return "0 FCFA";
        }
    }
}
