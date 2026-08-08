package com.airtribe.learntrack.util;

import com.airtribe.learntrack.exception.InvalidInputException;

/**
 * Simple helpers for validating console input.
 */
public final class InputValidator {
    private InputValidator() {
        // Utility class — prevent instantiation
    }

    public static String requireNonEmpty(String value, String fieldName) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public static int parsePositiveInt(String value, String fieldName) throws InvalidInputException {
        try {
            int number = Integer.parseInt(value.trim());
            if (number <= 0) {
                throw new InvalidInputException(fieldName + " must be a positive number.");
            }
            return number;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " must be a valid integer.");
        }
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return email.contains("@") && email.contains(".");
    }
}
