package com.jacob.smsRouting.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Service for managing phone number opt-out functionality.
 * 
 * Note: Currently uses in-memory storage. 
 * See FUTURE_IMPROVEMENTS.md for limitations and planned improvements.</p>
 */
@Service
public class OptOutService {
    /**
     * In-memory storage for opted-out phone numbers.
     * See FUTURE_IMPROVEMENTS.md for migration plan.
     */
    private final ConcurrentMap<String, Boolean> optedOutNumbers = new ConcurrentHashMap<>();

    /**
     * Adds a phone number to the opt-out list.
     * 
     * @param phoneNumber the phone number to opt out (E.164 format)
     */
    public void addOptOut(String phoneNumber) {
        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            optedOutNumbers.put(phoneNumber, true);
        }
    }

    /**
     * Checks if a phone number is opted out.
     * 
     * @param phoneNumber the phone number to check (E.164 format)
     * @return true if the phone number is opted out, false otherwise
     */
    public boolean isOptedOut(String phoneNumber) {
        return phoneNumber != null && optedOutNumbers.containsKey(phoneNumber);
    }
}
