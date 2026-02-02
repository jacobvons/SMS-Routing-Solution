package com.jacob.smsRouting.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OptOutServiceTest {

    private OptOutService optOutService;

    @BeforeEach
    void setUp() {
        optOutService = new OptOutService();
    }

    @Test
    void testAddOptOut_NumberIsOptedOut() {
        String phoneNumber = "+61491570156";
        optOutService.addOptOut(phoneNumber);
        assertTrue(optOutService.isOptedOut(phoneNumber));
    }

    @Test
    void testNotOptedOut_NumberIsNotOptedOut() {
        String phoneNumber = "+61491570156";
        assertFalse(optOutService.isOptedOut(phoneNumber));
    }

    @Test
    void testAddOptOut_NullNumber_DoesNotThrow() {
        assertDoesNotThrow(() -> optOutService.addOptOut(null));
    }

    @Test
    void testIsOptedOut_NullNumber_ReturnsFalse() {
        assertFalse(optOutService.isOptedOut(null));
    }
}
