package com.glowcart.util;

import java.math.BigDecimal;

/** Server-side checks used by the servlets. */
public class ValidationUtil {

    private ValidationUtil() {
    }

    /** Removes outer spaces and turns a missing value into empty text. */
    public static String clean(String text) {
        return text == null ? "" : text.trim();
    }

    public static boolean isLengthBetween(String text, int min, int max) {
        return text.length() >= min && text.length() <= max;
    }

    public static boolean isValidName(String name) {
        return isLengthBetween(name, 2, 100) && name.matches("[\\p{L}\\p{M} .'-]+");
    }

    public static boolean isValidEmail(String email) {
        return email.length() <= 100 && email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+");
    }

    /** Indian mobile number: 10 digits starting with 6, 7, 8 or 9. */
    public static boolean isValidPhone(String phone) {
        return phone.matches("[6-9][0-9]{9}");
    }

    public static boolean isValidPincode(String pincode) {
        return pincode.matches("[1-9][0-9]{5}");
    }

    /** 8 to 64 characters with at least one letter and one number. */
    public static boolean isValidPassword(String password) {
        return isLengthBetween(password, 8, 64)
                && password.matches(".*[A-Za-z].*")
                && password.matches(".*[0-9].*");
    }

    /** Converts text to a whole number, or returns the default value if it is not a number. */
    public static int parseInt(String text, int defaultValue) {
        try {
            return Integer.parseInt(clean(text));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** Returns the price, or null if the text is not a price from 1 to 100000 with up to 2 decimals. */
    public static BigDecimal parsePrice(String text) {
        String value = clean(text);
        if (!value.matches("[0-9]{1,6}(\\.[0-9]{1,2})?")) {
            return null;
        }
        BigDecimal price = new BigDecimal(value);
        boolean inRange = price.compareTo(BigDecimal.ONE) >= 0 && price.compareTo(new BigDecimal(100000)) <= 0;
        return inRange ? price : null;
    }

    /** Returns the amount, or null if the text is not a number. */
    public static BigDecimal parseAmount(String text) {
        try {
            return new BigDecimal(clean(text));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
