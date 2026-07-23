package com.minehaul.ussd.controller;

import com.minehaul.ussd.service.UssdService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/ussd")
@RequiredArgsConstructor
public class UssdController {

    private final UssdService ussdService;

    /**
     * Africa's Talking USSD callback endpoint.
     * Expects form parameters: phoneNumber, sessionId, text
     */
    @PostMapping(value = "/callback", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<String> handleUssdCallback(
            @RequestParam("phoneNumber") String phoneNumber,
            @RequestParam("sessionId") String sessionId,
            @RequestParam("text") String text) {

        String response = ussdService.processUssdRequest(phoneNumber, sessionId, text);
        return ResponseEntity.ok(response);
    }

    /**
     * JSON endpoint for testing USSD flow
     */
    @PostMapping("/simulate")
    public ResponseEntity<Map<String, String>> simulateUssd(
            @RequestBody Map<String, String> request) {
        String response = ussdService.processUssdRequest(
                request.get("phoneNumber"),
                request.get("sessionId"),
                request.get("text")
        );
        return ResponseEntity.ok(Map.of("response", response));
    }
}

