package com.studysprint.app.utils;

import com.studysprint.app.exceptions.ValidationException;

/**
 * Validates user-supplied inputs across task, assignment, exam, subject, and marks forms.
 * Demonstrates method overloading for default vs custom error messaging.
 */
public final class ValidationUtils {
    private ValidationUtils() {}

    public static String requireNonEmpty(String value, String fieldName) {
        return requireNonEmpty(value, fieldName, fieldName + " is required");
    }

    public static String requireNonEmpty(String value, String fieldName, String errorMessage) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName, errorMessage);
        }
        return value.trim();
    }

    public static double parseScore(String raw, String fieldName) {
        String clean = requireNonEmpty(raw, fieldName);
        try {
            double val = Double.parseDouble(clean);
            if (val < 0) {
                throw new ValidationException(fieldName, fieldName + " cannot be negative");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new ValidationException(fieldName, "Enter a valid number for " + fieldName);
        }
    }

    public static int parsePositiveInt(String raw, String fieldName, int defaultValue) {
        if (raw == null || raw.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            int parsed = Integer.parseInt(raw.trim());
            if (parsed <= 0) {
                throw new ValidationException(fieldName, fieldName + " must be greater than zero");
            }
            return parsed;
        } catch (NumberFormatException ex) {
            throw new ValidationException(fieldName, "Enter a valid whole number for " + fieldName);
        }
    }
}
