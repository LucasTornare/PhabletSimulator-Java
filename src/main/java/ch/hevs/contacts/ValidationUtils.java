package ch.hevs.contacts;

import java.util.regex.Pattern;

/**
 * Utility class for validating contact information.
 * Supports email and phone number validation.
 */
public class ValidationUtils {

    // Simple email validation pattern
    // Matches basic email format: text@text.text
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // Simple phone number validation pattern
    // Allows digits, spaces, dashes, parentheses, plus sign
    // Must contain at least 7 digits
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[+\\s\\-()0-9]{7,}$");

    /**
     * Validates an email address.
     *
     * @param email The email to validate.
     * @return {@code true} if the email is valid, {@code false} otherwise.
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates a phone number.
     *
     * @param phone The phone number to validate.
     * @return {@code true} if the phone number is valid, {@code false} otherwise.
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }

        // Remove all non-digit characters for counting
        String digitsOnly = phone.replaceAll("[^0-9]", "");

        // Must have at least 7 digits
        if (digitsOnly.length() < 7) {
            return false;
        }

        // Check if it contains only valid characters
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Gets a validation message for an email.
     *
     * @param email The email to validate.
     * @return Empty string if valid, error message otherwise.
     */
    public static String getEmailValidationMessage(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Email is required";
        }
        if (!isValidEmail(email)) {
            return "Please enter a valid email address (e.g., user@example.com)";
        }
        return "";
    }

    /**
     * Gets a validation message for a phone number.
     *
     * @param phone The phone number to validate.
     * @return Empty string if valid, error message otherwise.
     */
    public static String getPhoneValidationMessage(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return "Phone number is required";
        }

        // Remove all non-digit characters for counting
        String digitsOnly = phone.replaceAll("[^0-9]", "");

        if (digitsOnly.length() < 7) {
            return "Phone number must contain at least 7 digits";
        }

        if (!isValidPhone(phone)) {
            return "Please enter a valid phone number (digits, spaces, dashes, parentheses, or plus sign allowed)";
        }
        return "";
    }
}
