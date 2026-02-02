package com.jacob.smsRouting.util;

import com.jacob.smsRouting.exception.InvalidPhoneNumberException;

/**
 * Validator class for phone number validation.
 * Provides comprehensive validation for E.164 format phone numbers.
 */
public class PhoneNumberValidator {

    /**
     * E.164 international phone number format regex pattern.
     * Pattern breakdown:
     * - ^\+ : Must start with a plus sign
     * - [1-9] : First digit must be 1-9 (country codes don't start with 0)
     * - \d{0,14} : Followed by 0-14 additional digits (total 1-15 digits after +)
     * - $ : End of string (no extra characters allowed)
     * Examples: +61491570156, +6421234567, +12025551234
     */
    private static final String E164_PHONE_NUMBER_PATTERN = "^\\+[1-9]\\d{0,14}$";

    /**
     * Minimum length for a valid phone number (including the + sign)
     */
    private static final int MIN_LENGTH = 2; // +1 (minimum)

    /**
     * Maximum length for a valid phone number (including the + sign)
     */
    private static final int MAX_LENGTH = 16; // +15 digits (E.164 max)

    /**
     * Comprehensive validation of a phone number.
     * Validates null/empty, whitespace, length, format, and E.164 compliance.
     * 
     * @param phoneNumber the phone number to validate
     * @throws InvalidPhoneNumberException if phone number is invalid
     */
    public static void validate(String phoneNumber) {
        validateNotNullOrEmpty(phoneNumber);
        validateNoWhitespace(phoneNumber);
        validateLength(phoneNumber);
        validateStartsWithPlus(phoneNumber);
        validateFormat(phoneNumber);
    }

    /**
     * Validates that a phone number is not null or empty.
     * 
     * @param phoneNumber the phone number to validate
     * @throws InvalidPhoneNumberException if phone number is null or empty
     */
    private static void validateNotNullOrEmpty(String phoneNumber) {
        if (phoneNumber == null) {
            throw new InvalidPhoneNumberException("Phone number cannot be null");
        }
        if (phoneNumber.isEmpty()) {
            throw new InvalidPhoneNumberException("Phone number cannot be empty");
        }
    }

    /**
     * Validates that a phone number contains no whitespace characters.
     * E.164 format does not allow spaces, tabs, or other whitespace.
     * 
     * @param phoneNumber the phone number to validate
     * @throws InvalidPhoneNumberException if phone number contains whitespace
     */
    private static void validateNoWhitespace(String phoneNumber) {
        for (int i = 0; i < phoneNumber.length(); i++) {
            if (Character.isWhitespace(phoneNumber.charAt(i))) {
                throw new InvalidPhoneNumberException(
                    "Phone number cannot contain whitespace. E.164 format requires continuous digits after '+'"
                );
            }
        }
    }

    /**
     * Validates that a phone number has a valid length.
     * 
     * @param phoneNumber the phone number to validate
     * @throws InvalidPhoneNumberException if phone number length is invalid
     */
    private static void validateLength(String phoneNumber) {
        int length = phoneNumber.length();
        if (length < MIN_LENGTH) {
            throw new InvalidPhoneNumberException(
                String.format("Phone number is too short. Minimum length is %d characters (including +)", MIN_LENGTH)
            );
        }
        if (length > MAX_LENGTH) {
            throw new InvalidPhoneNumberException(
                String.format("Phone number is too long. Maximum length is %d characters (including +)", MAX_LENGTH)
            );
        }
    }

    /**
     * Validates that a phone number starts with a plus sign.
     * 
     * @param phoneNumber the phone number to validate
     * @throws InvalidPhoneNumberException if phone number doesn't start with +
     */
    private static void validateStartsWithPlus(String phoneNumber) {
        if (!phoneNumber.startsWith("+")) {
            throw new InvalidPhoneNumberException("Phone number must start with '+' (E.164 format required)");
        }
    }

    /**
     * Validates that a phone number matches the E.164 format pattern.
     * 
     * @param phoneNumber the phone number to validate
     * @throws InvalidPhoneNumberException if phone number doesn't match E.164 format
     */
    private static void validateFormat(String phoneNumber) {
        if (!phoneNumber.matches(E164_PHONE_NUMBER_PATTERN)) {
            throw new InvalidPhoneNumberException(
                "Invalid phone number format. Expected E.164 format: +[country code][number] (e.g., +61491570156)"
            );
        }
    }

    /**
     * Checks if a phone number is valid without throwing exceptions.
     * 
     * @param phoneNumber the phone number to check
     * @return true if phone number is valid, false otherwise
     */
    public static boolean isValid(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return false;
        }
        return phoneNumber.matches(E164_PHONE_NUMBER_PATTERN);
    }
}
