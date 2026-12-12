package inventorysalestracker.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Validator {

    // Turns text like "5" into the number 5. Rejects "abc", "2.5", and "".
    public static int parseInt(String text, String fieldName) {
        if (text == null) {
            text = "";
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
    }

        // Turns text like "850.50" into the number 850.5. Rejects "abc", "", "NaN" and "Infinity".
    public static double parseDouble(String text, String fieldName) {
        if (text == null) {
            text = "";
        }
        try {
            double value = Double.parseDouble(text.trim());

            // "NaN" (not a number) and "Infinity" are accepted by Java, but are not real prices
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new IllegalArgumentException(fieldName + " must be a number.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number.");
        }
    }

    // Turns text like "2026-11-25" into a LocalDate. Rejects anything else.
    public static LocalDate parseDate(String text) {
        if (text == null) {
            text = "";
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                "Date must be in the format yyyy-MM-dd (example: 2026-11-25).");
        }
    }
}