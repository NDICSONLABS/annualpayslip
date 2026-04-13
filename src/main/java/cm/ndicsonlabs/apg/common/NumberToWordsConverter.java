package cm.ndicsonlabs.apg.common;

public class NumberToWordsConverter {
    private static final String[] units = {
            "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
            "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
            "Seventeen", "Eighteen", "Nineteen"
    };

    private static final String[] tens = {
            "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    };
    public static String convertStr(String input) {
        if (input == null) return "0 FCFA";
        // Remove common non-digit characters except dot and minus (allow thousands separators)
        String cleaned = input.trim().replaceAll("[^0-9.\\-]", "");
        if (cleaned.isEmpty() || cleaned.equals(".") || cleaned.equals("-")) return "0 FCFA";
        try {
            // Prefer BigDecimal for accuracy with large/decimal values
            int bd = Integer.parseInt(cleaned);
            String inWords = convert(bd);
            return (inWords+" FCFA").toUpperCase();
        } catch (NumberFormatException e) {
            return "0 FCFA";
        }
        }

    public static String convert(int number) {
        if (number == 0) {
            return "Zero";
        }
        if (number < 0) {
            return "Minus " + convert(-number);
        }
        String words = "";

        if ((number / 1000000) > 0) {
            words += convert(number / 1000000) + " Million ";
            number %= 1000000;
        }
        if ((number / 1000) > 0) {
            words += convert(number / 1000) + " Thousand ";
            number %= 1000;
        }
        if ((number / 100) > 0) {
            words += convert(number / 100) + " Hundred ";
            number %= 100;
        }
        if (number > 0) {
            if (number < 20) {
                words += units[number] + " ";
            } else {
                words += tens[number / 10] + " ";
                if ((number % 10) > 0) {
                    words += units[number % 10] + " ";
                }
            }
        }
        return words.trim();
    }
}
