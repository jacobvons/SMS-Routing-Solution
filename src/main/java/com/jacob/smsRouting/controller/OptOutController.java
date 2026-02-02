package com.jacob.smsRouting.controller;

import com.jacob.smsRouting.service.OptOutService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/optout")
public class OptOutController {

    private final OptOutService optOutService;

    public OptOutController(OptOutService optOutService) {
        this.optOutService = optOutService;
    }

    @PostMapping("/{phoneNumber}")
    public ResponseEntity<Map<String, String>> addOptOut(@PathVariable String phoneNumber) {
        optOutService.addOptOut(phoneNumber);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Phone number " + phoneNumber + " has been opted out");
        response.put("phoneNumber", phoneNumber);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
