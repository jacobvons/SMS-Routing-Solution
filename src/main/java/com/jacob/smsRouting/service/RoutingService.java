package com.jacob.smsRouting.service;

import com.jacob.smsRouting.model.Carrier;
import com.jacob.smsRouting.util.PhoneNumberValidator;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class RoutingService {
    /**
     * Australia country code prefix (+61)
     */
    private static final String AUSTRALIA_PREFIX = "+61";

    /**
     * New Zealand country code prefix (+64)
     */
    private static final String NEW_ZEALAND_PREFIX = "+64";

    private final AtomicBoolean useTelstra = new AtomicBoolean(true);

    public Carrier routeByPhoneNumber(String phoneNumber) {
        // Validate phone number using comprehensive validator
        PhoneNumberValidator.validate(phoneNumber);

        // Extract country code (first 1-3 digits after +)
        if (phoneNumber.startsWith(AUSTRALIA_PREFIX)) {
            // Alternate between Telstra and Optus for AU numbers
            boolean shouldUseTelstra = useTelstra.getAndSet(!useTelstra.get());
            return shouldUseTelstra ? Carrier.TELSTRA : Carrier.OPTUS;
        } else if (phoneNumber.startsWith(NEW_ZEALAND_PREFIX)) {
            return Carrier.SPARK;
        } else {
            return Carrier.GLOBAL;
        }
    }
}
