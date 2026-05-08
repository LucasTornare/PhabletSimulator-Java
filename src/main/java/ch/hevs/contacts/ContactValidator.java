package ch.hevs.contacts;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates contact data including phone numbers and email addresses.
 * Provides structured validation results for better error handling.
 */
public class ContactValidator {

    /**
     * Validates a contact's data.
     *
     * @param contact The contact to validate.
     * @return A ValidationResult containing any errors found.
     */
    public ValidationResult validate(Contact contact) {
        ValidationResult result = new ValidationResult();

        if (contact == null) {
            result.addError("Contact cannot be null");
            return result;
        }

        // Validate phone numbers
        if (contact.getPhones() != null) {
            for (LabeledValue phone : contact.getPhones()) {
                if (!ValidationUtils.isValidPhone(phone.getValue())) {
                    String message = ValidationUtils.getPhoneValidationMessage(phone.getValue());
                    result.addError(
                            "Invalid phone number (" + phone.getLabel() + "): " + phone.getValue() + " - " + message);
                }
            }
        }

        // Validate email addresses
        if (contact.getEmails() != null) {
            for (LabeledValue email : contact.getEmails()) {
                if (!ValidationUtils.isValidEmail(email.getValue())) {
                    String message = ValidationUtils.getEmailValidationMessage(email.getValue());
                    result.addError("Invalid email (" + email.getLabel() + "): " + email.getValue() + " - " + message);
                }
            }
        }

        return result;
    }

    /**
     * Container for validation results.
     */
    public static class ValidationResult {
        private final List<String> errors = new ArrayList<>();

        /**
         * Adds an error message to the result.
         *
         * @param error The error message.
         */
        public void addError(String error) {
            errors.add(error);
        }

        /**
         * Checks if the validation passed (no errors).
         *
         * @return {@code true} if valid, {@code false} if there are errors.
         */
        public boolean isValid() {
            return errors.isEmpty();
        }

        /**
         * Gets all error messages.
         *
         * @return List of error messages.
         */
        public List<String> getErrors() {
            return new ArrayList<>(errors);
        }

        /**
         * Gets a formatted error message string.
         *
         * @return All errors joined with newlines.
         */
        public String getErrorMessage() {
            return String.join("\n", errors);
        }
    }
}
