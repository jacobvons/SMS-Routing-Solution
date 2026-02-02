package com.jacob.smsRouting.util;

import com.jacob.smsRouting.exception.InvalidPhoneNumberException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhoneNumberValidatorTest {

    // Tests for comprehensive validate method - Valid cases
    @Test
    void testValidate_ValidPhoneNumber_DoesNotThrow() {
        assertDoesNotThrow(() -> PhoneNumberValidator.validate("+61491570156"));
        assertDoesNotThrow(() -> PhoneNumberValidator.validate("+6421234567"));
        assertDoesNotThrow(() -> PhoneNumberValidator.validate("+12025551234"));
        assertDoesNotThrow(() -> PhoneNumberValidator.validate("+1"));
        assertDoesNotThrow(() -> PhoneNumberValidator.validate("+123456789012345"));
    }

    // Tests for null and empty
    @Test
    void testValidate_Null_ThrowsException() {
        InvalidPhoneNumberException exception = assertThrows(
            InvalidPhoneNumberException.class,
            () -> PhoneNumberValidator.validate(null)
        );
        assertTrue(exception.getMessage().contains("cannot be null"));
    }

    @Test
    void testValidate_Empty_ThrowsException() {
        InvalidPhoneNumberException exception = assertThrows(
            InvalidPhoneNumberException.class,
            () -> PhoneNumberValidator.validate("")
        );
        assertTrue(exception.getMessage().contains("cannot be empty"));
    }

    // Tests for whitespace validation
    @Test
    void testValidate_WithLeadingWhitespace_ThrowsException() {
        InvalidPhoneNumberException exception = assertThrows(
            InvalidPhoneNumberException.class,
            () -> PhoneNumberValidator.validate(" +61491570156")
        );
        assertTrue(exception.getMessage().contains("whitespace"));
    }

    @Test
    void testValidate_WithTrailingWhitespace_ThrowsException() {
        InvalidPhoneNumberException exception = assertThrows(
            InvalidPhoneNumberException.class,
            () -> PhoneNumberValidator.validate("+61491570156 ")
        );
        assertTrue(exception.getMessage().contains("whitespace"));
    }

    @Test
    void testValidate_WithEmbeddedWhitespace_ThrowsException() {
        InvalidPhoneNumberException exception = assertThrows(
            InvalidPhoneNumberException.class,
            () -> PhoneNumberValidator.validate("+61 491 570 156")
        );
        assertTrue(exception.getMessage().contains("whitespace"));
    }

    @Test
    void testValidate_WithTabCharacter_ThrowsException() {
        InvalidPhoneNumberException exception = assertThrows(
            InvalidPhoneNumberException.class,
            () -> PhoneNumberValidator.validate("+61\t491570156")
        );
        assertTrue(exception.getMessage().contains("whitespace"));
    }

    @Test
    void testValidate_WithNewlineCharacter_ThrowsException() {
        InvalidPhoneNumberException exception = assertThrows(
            InvalidPhoneNumberException.class,
            () -> PhoneNumberValidator.validate("+61\n491570156")
        );
        assertTrue(exception.getMessage().contains("whitespace"));
    }

    // Tests for length validation
    @Test
    void testValidate_TooShort_ThrowsException() {
        InvalidPhoneNumberException exception = assertThrows(
            InvalidPhoneNumberException.class,
            () -> PhoneNumberValidator.validate("+")
        );
        assertTrue(exception.getMessage().contains("too short"));
    }

    @Test
    void testValidate_TooLong_ThrowsException() {
        InvalidPhoneNumberException exception = assertThrows(
            InvalidPhoneNumberException.class,
            () -> PhoneNumberValidator.validate("+1234567890123456")
        );
        assertTrue(exception.getMessage().contains("too long"));
    }

    // Tests for format validation
    @Test
    void testValidate_DoesNotStartWithPlus_ThrowsException() {
        InvalidPhoneNumberException exception = assertThrows(
            InvalidPhoneNumberException.class,
            () -> PhoneNumberValidator.validate("61491570156")
        );
        assertTrue(exception.getMessage().contains("must start with '+'"));
    }

    @Test
    void testValidate_InvalidFormat_ThrowsException() {
        assertThrows(InvalidPhoneNumberException.class, () -> PhoneNumberValidator.validate("invalid"));
        assertThrows(InvalidPhoneNumberException.class, () -> PhoneNumberValidator.validate("+061491570156"));
        assertThrows(InvalidPhoneNumberException.class, () -> PhoneNumberValidator.validate("+abc"));
        assertThrows(InvalidPhoneNumberException.class, () -> PhoneNumberValidator.validate("++61491570156"));
    }

    // Tests for isValid (non-throwing validation)
    @Test
    void testIsValid_ValidPhoneNumber_ReturnsTrue() {
        assertTrue(PhoneNumberValidator.isValid("+61491570156"));
        assertTrue(PhoneNumberValidator.isValid("+6421234567"));
        assertTrue(PhoneNumberValidator.isValid("+12025551234"));
    }

    @Test
    void testIsValid_InvalidPhoneNumber_ReturnsFalse() {
        assertFalse(PhoneNumberValidator.isValid("invalid"));
        assertFalse(PhoneNumberValidator.isValid("61491570156"));
        assertFalse(PhoneNumberValidator.isValid("+"));
        assertFalse(PhoneNumberValidator.isValid(null));
        assertFalse(PhoneNumberValidator.isValid(""));
    }
}
