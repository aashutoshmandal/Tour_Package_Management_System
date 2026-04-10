package com.tourbooking.validation;

import java.util.regex.Pattern;

/**
 * InputValidator
 * -----------------------------------------------
 * Central class for all input validation rules.
 *
 * Rules implemented:
 *  - Full Name  : letters and spaces only, 2–100 chars
 *  - Email      : standard format e.g. aashutosh987@gmail.com
 *  - Password   : minimum 6 characters
 *  - Phone      : exactly 10 digits (e.g. 9812345678)
 *  - Address    : must contain at least some letters, 5–255 chars
 *  - Price      : positive decimal number
 *  - Duration   : positive integer
 *  - Capacity   : positive integer
 *
 * Each method returns a ValidationResult containing:
 *   - isValid  : true/false
 *   - message  : user-friendly error message (empty if valid)
 */
public class InputValidator {

    // ----------------------------------------------------------------
    // Regex patterns
    // ----------------------------------------------------------------

    /** Letters (including Unicode like Nepali names) and spaces only */
    private static final Pattern NAME_PATTERN =
        Pattern.compile("^[a-zA-Z\\s]{2,100}$");

    /** Standard email: something@domain.extension */
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");

    /** Exactly 10 digits */
    private static final Pattern PHONE_PATTERN =
        Pattern.compile("^\\d{10}$");

    /** Address must contain at least one letter (not just numbers/symbols) */
    private static final Pattern ADDRESS_LETTERS =
        Pattern.compile(".*[a-zA-Z].*");

    // ----------------------------------------------------------------
    // Full Name Validation
    // Rule: letters and spaces only, 2–100 characters
    // ----------------------------------------------------------------
    public static ValidationResult validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return ValidationResult.fail("Full name is required.");
        }
        String trimmed = name.trim();
        if (!NAME_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.fail(
                "Full name must contain letters only (no numbers or special characters).");
        }
        return ValidationResult.ok();
    }

    // ----------------------------------------------------------------
    // Email Validation
    // Rule: must match format like aashutosh987@gmail.com
    // ----------------------------------------------------------------
    public static ValidationResult validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return ValidationResult.fail("Email address is required.");
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return ValidationResult.fail(
                "Email must be a valid format, e.g. aashutosh987@gmail.com");
        }
        return ValidationResult.ok();
    }

    // ----------------------------------------------------------------
    // Password Validation
    // Rule: minimum 6 characters
    // ----------------------------------------------------------------
    public static ValidationResult validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return ValidationResult.fail("Password is required.");
        }
        if (password.length() < 6) {
            return ValidationResult.fail(
                "Password must be at least 6 characters long.");
        }
        return ValidationResult.ok();
    }

    // ----------------------------------------------------------------
    // Confirm Password Validation
    // Rule: must match the original password
    // ----------------------------------------------------------------
    public static ValidationResult validateConfirmPassword(String password, String confirm) {
        if (confirm == null || confirm.isEmpty()) {
            return ValidationResult.fail("Please confirm your password.");
        }
        if (!password.equals(confirm)) {
            return ValidationResult.fail("Passwords do not match.");
        }
        return ValidationResult.ok();
    }

    // ----------------------------------------------------------------
    // Phone Number Validation
    // Rule: exactly 10 digits, no spaces or dashes
    // ----------------------------------------------------------------
    public static ValidationResult validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            // Phone is optional during registration — only validate if provided
            return ValidationResult.ok();
        }
        String trimmed = phone.trim();
        if (!PHONE_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.fail(
                "Phone number must be exactly 10 digits (e.g. 9812345678).");
        }
        return ValidationResult.ok();
    }

    // ----------------------------------------------------------------
    // Phone Number Validation (required version)
    // ----------------------------------------------------------------
    public static ValidationResult validatePhoneRequired(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return ValidationResult.fail("Phone number is required.");
        }
        return validatePhone(phone);
    }

    // ----------------------------------------------------------------
    // Address Validation
    // Rule: must contain letters, 5–255 characters
    // ----------------------------------------------------------------
    public static ValidationResult validateAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            // Address is optional — only validate if provided
            return ValidationResult.ok();
        }
        String trimmed = address.trim();
        if (trimmed.length() < 5) {
            return ValidationResult.fail(
                "Address must be at least 5 characters.");
        }
        if (!ADDRESS_LETTERS.matcher(trimmed).matches()) {
            return ValidationResult.fail(
                "Address must contain letters (e.g. Kathmandu, Nepal).");
        }
        if (trimmed.length() > 255) {
            return ValidationResult.fail(
                "Address must not exceed 255 characters.");
        }
        return ValidationResult.ok();
    }

    // ----------------------------------------------------------------
    // Package Title Validation
    // ----------------------------------------------------------------
    public static ValidationResult validatePackageTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return ValidationResult.fail("Package title is required.");
        }
        if (title.trim().length() < 3) {
            return ValidationResult.fail("Package title must be at least 3 characters.");
        }
        return ValidationResult.ok();
    }

    // ----------------------------------------------------------------
    // Destination Validation
    // ----------------------------------------------------------------
    public static ValidationResult validateDestination(String destination) {
        if (destination == null || destination.trim().isEmpty()) {
            return ValidationResult.fail("Destination is required.");
        }
        if (!ADDRESS_LETTERS.matcher(destination.trim()).matches()) {
            return ValidationResult.fail("Destination must contain letters.");
        }
        return ValidationResult.ok();
    }

    // ----------------------------------------------------------------
    // Price Validation
    // Rule: must be a positive number
    // ----------------------------------------------------------------
    public static ValidationResult validatePrice(String priceStr) {
        if (priceStr == null || priceStr.trim().isEmpty()) {
            return ValidationResult.fail("Price is required.");
        }
        try {
            double price = Double.parseDouble(priceStr.trim());
            if (price <= 0) {
                return ValidationResult.fail("Price must be greater than zero.");
            }
        } catch (NumberFormatException e) {
            return ValidationResult.fail("Price must be a valid number (e.g. 1500.00).");
        }
        return ValidationResult.ok();
    }

    // ----------------------------------------------------------------
    // Duration Validation
    // Rule: must be a positive integer
    // ----------------------------------------------------------------
    public static ValidationResult validateDuration(String durationStr) {
        if (durationStr == null || durationStr.trim().isEmpty()) {
            return ValidationResult.fail("Duration is required.");
        }
        try {
            int duration = Integer.parseInt(durationStr.trim());
            if (duration <= 0) {
                return ValidationResult.fail("Duration must be at least 1 day.");
            }
            if (duration > 365) {
                return ValidationResult.fail("Duration cannot exceed 365 days.");
            }
        } catch (NumberFormatException e) {
            return ValidationResult.fail("Duration must be a whole number (e.g. 7).");
        }
        return ValidationResult.ok();
    }

    // ----------------------------------------------------------------
    // Capacity Validation
    // ----------------------------------------------------------------
    public static ValidationResult validateCapacity(String capacityStr) {
        if (capacityStr == null || capacityStr.trim().isEmpty()) {
            return ValidationResult.fail("Capacity is required.");
        }
        try {
            int cap = Integer.parseInt(capacityStr.trim());
            if (cap < 1) {
                return ValidationResult.fail("Capacity must be at least 1.");
            }
            if (cap > 1000) {
                return ValidationResult.fail("Capacity cannot exceed 1000.");
            }
        } catch (NumberFormatException e) {
            return ValidationResult.fail("Capacity must be a whole number (e.g. 20).");
        }
        return ValidationResult.ok();
    }

    // ----------------------------------------------------------------
    // Inner class: ValidationResult
    // Wraps the result of any validation check
    // ----------------------------------------------------------------
    public static class ValidationResult {

        /** True if validation passed */
        public final boolean isValid;

        /** Error message to show user (empty string if valid) */
        public final String message;

        private ValidationResult(boolean isValid, String message) {
            this.isValid = isValid;
            this.message = message;
        }

        /** Factory: create a passing result */
        public static ValidationResult ok() {
            return new ValidationResult(true, "");
        }

        /** Factory: create a failing result with an error message */
        public static ValidationResult fail(String message) {
            return new ValidationResult(false, message);
        }
    }
}
