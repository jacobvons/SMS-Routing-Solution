package com.jacob.smsRouting.service;

import com.jacob.smsRouting.exception.InvalidPhoneNumberException;
import com.jacob.smsRouting.model.Carrier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoutingServiceTest {

    private RoutingService routingService;

    @BeforeEach
    void setUp() {
        routingService = new RoutingService();
    }

    @Test
    void testRouteAU_Number_ReturnsTelstraOrOptus() {
        String auNumber = "+61491570156";
        Carrier carrier = routingService.routeByPhoneNumber(auNumber);
        assertTrue(carrier == Carrier.TELSTRA || carrier == Carrier.OPTUS);
    }

    @Test
    void testRouteAU_Number_Alternates() {
        String auNumber = "+61491570156";
        Carrier first = routingService.routeByPhoneNumber(auNumber);
        Carrier second = routingService.routeByPhoneNumber(auNumber);
        Carrier third = routingService.routeByPhoneNumber(auNumber);
        
        // Should alternate between Telstra and Optus
        assertNotEquals(first, second);
        assertEquals(first, third);
    }

    @Test
    void testRouteNZ_Number_ReturnsSpark() {
        String nzNumber = "+6421234567";
        Carrier carrier = routingService.routeByPhoneNumber(nzNumber);
        assertEquals(Carrier.SPARK, carrier);
    }

    @Test
    void testRouteOther_Number_ReturnsGlobal() {
        String usNumber = "+12025551234";
        Carrier carrier = routingService.routeByPhoneNumber(usNumber);
        assertEquals(Carrier.GLOBAL, carrier);
    }

    @Test
    void testRouteNull_ThrowsException() {
        InvalidPhoneNumberException exception = assertThrows(InvalidPhoneNumberException.class, () -> {
            routingService.routeByPhoneNumber(null);
        });
        assertTrue(exception.getMessage().contains("cannot be null"));
    }

    @Test
    void testRouteEmpty_ThrowsException() {
        InvalidPhoneNumberException exception = assertThrows(InvalidPhoneNumberException.class, () -> {
            routingService.routeByPhoneNumber("");
        });
        assertTrue(exception.getMessage().contains("cannot be empty"));
    }

    @Test
    void testRouteInvalidFormat_ThrowsException() {
        // Comprehensive validation now checks format, so invalid formats throw exceptions
        String invalidFormat = "+061491570156"; // Starts with 0 after +
        assertThrows(InvalidPhoneNumberException.class, () -> {
            routingService.routeByPhoneNumber(invalidFormat);
        });
    }

    @Test
    void testRouteWithWhitespace_ThrowsException() {
        // Comprehensive validation now checks for whitespace
        String withWhitespace = "+61 491 570 156";
        assertThrows(InvalidPhoneNumberException.class, () -> {
            routingService.routeByPhoneNumber(withWhitespace);
        });
    }

    @Test
    void testRouteTooShort_ThrowsException() {
        // Comprehensive validation now checks length
        String tooShort = "+";
        assertThrows(InvalidPhoneNumberException.class, () -> {
            routingService.routeByPhoneNumber(tooShort);
        });
    }

    @Test
    void testRouteTooLong_ThrowsException() {
        // Comprehensive validation now checks length
        String tooLong = "+1234567890123456";
        assertThrows(InvalidPhoneNumberException.class, () -> {
            routingService.routeByPhoneNumber(tooLong);
        });
    }
}
