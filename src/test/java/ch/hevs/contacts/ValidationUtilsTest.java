package ch.hevs.contacts;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ValidationUtilsTest {

    // Email validation tests
    @Test
    public void testValidEmail() {
        assertTrue(ValidationUtils.isValidEmail("user@example.com"));
        assertTrue(ValidationUtils.isValidEmail("john.doe@company.co.uk"));
        assertTrue(ValidationUtils.isValidEmail("test_user@domain.org"));
        assertTrue(ValidationUtils.isValidEmail("admin123@test-site.com"));
        assertTrue(ValidationUtils.isValidEmail("a@b.co"));
    }

    @Test
    public void testInvalidEmail() {
        assertFalse(ValidationUtils.isValidEmail("invalidemail"));
        assertFalse(ValidationUtils.isValidEmail("test@"));
        assertFalse(ValidationUtils.isValidEmail("@example.com"));
        assertFalse(ValidationUtils.isValidEmail("user@.com"));
        assertFalse(ValidationUtils.isValidEmail("user@domain"));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail("   "));
    }

    @Test
    public void testEmailValidationMessage() {
        String message = ValidationUtils.getEmailValidationMessage("invalidemail");
        assertNotNull(message);
        assertFalse(message.isEmpty());
        assertTrue(message.contains("valid email"));
        
        String messageEmpty = ValidationUtils.getEmailValidationMessage("");
        assertTrue(messageEmpty.contains("required"));
    }

    // Phone validation tests
    @Test
    public void testValidPhone() {
        assertTrue(ValidationUtils.isValidPhone("+1 (555) 123-4567"));
        assertTrue(ValidationUtils.isValidPhone("123-456-7890"));
        assertTrue(ValidationUtils.isValidPhone("+41 12 345 67 89"));
        assertTrue(ValidationUtils.isValidPhone("1234567"));
        assertTrue(ValidationUtils.isValidPhone("(555) 123-4567"));
        assertTrue(ValidationUtils.isValidPhone("+1-555-123-4567"));
        assertTrue(ValidationUtils.isValidPhone("555 123 4567"));
    }

    @Test
    public void testInvalidPhone() {
        assertFalse(ValidationUtils.isValidPhone("123")); // Too few digits
        assertFalse(ValidationUtils.isValidPhone("abc")); // No digits
        assertFalse(ValidationUtils.isValidPhone("12abc67")); // Invalid characters
        assertFalse(ValidationUtils.isValidPhone("")); // Empty
        assertFalse(ValidationUtils.isValidPhone(null)); // Null
        assertFalse(ValidationUtils.isValidPhone("   ")); // Whitespace only
        assertFalse(ValidationUtils.isValidPhone("123 45")); // Less than 7 digits
    }

    @Test
    public void testPhoneValidationMessage() {
        String message = ValidationUtils.getPhoneValidationMessage("123");
        assertNotNull(message);
        assertFalse(message.isEmpty());
        assertTrue(message.contains("7 digits"));
        
        String messageEmpty = ValidationUtils.getPhoneValidationMessage("");
        assertTrue(messageEmpty.contains("required"));
    }

    @Test
    public void testPhoneWithMinimumDigits() {
        assertTrue(ValidationUtils.isValidPhone("1234567")); // Exactly 7 digits
        assertFalse(ValidationUtils.isValidPhone("123456")); // Only 6 digits
    }

    @Test
    public void testPhoneWithSpacesAndDashes() {
        assertTrue(ValidationUtils.isValidPhone("123-456-7890"));
        assertTrue(ValidationUtils.isValidPhone("123 456 7890"));
        assertTrue(ValidationUtils.isValidPhone("123-456 7890"));
    }

    @Test
    public void testEmailWithSpecialCharacters() {
        assertTrue(ValidationUtils.isValidEmail("user.name+tag@example.com"));
        assertTrue(ValidationUtils.isValidEmail("user_123@test.org"));
        assertTrue(ValidationUtils.isValidEmail("admin@sub-domain.example.com"));
    }
}
