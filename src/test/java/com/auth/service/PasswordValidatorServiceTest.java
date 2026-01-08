package com.auth.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordValidatorServiceTest {

    private final PasswordValidatorService validator = new PasswordValidatorService();

    @Test
    void testValidPassword() {
        assertTrue(validator.isValid("SecureP@ss123"));
    }

    @Test
    void testPasswordTooShort() {
        assertFalse(validator.isValid("Short1!"));
    }

    @Test
    void testPasswordNoUppercase() {
        assertFalse(validator.isValid("lowercase1!"));
    }

    @Test
    void testPasswordNoLowercase() {
        assertFalse(validator.isValid("UPPERCASE1!"));
    }

    @Test
    void testPasswordNoDigit() {
        assertFalse(validator.isValid("NoDigits!@"));
    }

    @Test
    void testPasswordNoSpecialChar() {
        assertFalse(validator.isValid("NoSpecial123"));
    }
}
