package com.canteenx.util;

import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Static utility class for input validation.
 * Provides methods to validate common user inputs throughout the application.
 */
public final class InputValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");

    // Private constructor to prevent instantiation
    private InputValidator() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Validates an email address using a basic regex pattern.
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Checks if a string is non-empty and not just whitespace.
     */
    public static boolean isNonEmpty(String str) {
        return str != null && !str.trim().isEmpty();
    }

    /**
     * Checks if a string represents a positive integer.
     */
    public static boolean isPositiveInt(String str) {
        if (str == null || str.trim().isEmpty()) {
            return false;
        }
        try {
            int value = Integer.parseInt(str.trim());
            return value > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Checks if a string represents a positive double.
     */
    public static boolean isPositiveDouble(String str) {
        if (str == null || str.trim().isEmpty()) {
            return false;
        }
        try {
            double value = Double.parseDouble(str.trim());
            return value > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validates a phone number (must be exactly 10 digits).
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Safely reads an integer from the scanner. Returns -1 on invalid input.
     * Consumes the trailing newline.
     */
    public static int readIntChoice(Scanner scanner) {
        try {
            String line = scanner.nextLine().trim();
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Safely reads a double from the scanner. Returns -1 on invalid input.
     * Consumes the trailing newline.
     */
    public static double readDouble(Scanner scanner) {
        try {
            String line = scanner.nextLine().trim();
            return Double.parseDouble(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
