package com.minehaul.ussd.service;

import com.minehaul.ussd.model.UssdSession;
import com.minehaul.ussd.repository.UssdSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UssdService {

    private final UssdSessionRepository ussdSessionRepository;

    /**
     * Process USSD request from Africa's Talking.
     * USSD flow:
     * Dial *123#
     * 1. Post a hauling job
     * 2. Find available jobs
     * 3. Check job status
     * 4. Rent equipment
     * 5. Talk to support
     */
    public String processUssdRequest(String phoneNumber, String sessionId, String userInput) {
        // Get or create session
        Optional<UssdSession> existingSession = ussdSessionRepository.findBySessionId(sessionId);
        UssdSession session;

        if (userInput == null || userInput.isEmpty() || userInput.equals("")) {
            // New session - show main menu
            session = UssdSession.builder()
                    .phoneNumber(phoneNumber)
                    .sessionId(sessionId != null ? sessionId : UUID.randomUUID().toString())
                    .menuState("MAIN")
                    .createdAt(LocalDateTime.now())
                    .lastUpdated(LocalDateTime.now())
                    .active(true)
                    .build();
            ussdSessionRepository.save(session);
            return "CON Welcome to MineHaul!\n" +
                    "1. Post a hauling job\n" +
                    "2. Find jobs\n" +
                    "3. Check job status\n" +
                    "4. Rent equipment\n" +
                    "5. Talk to support\n" +
                    "0. Exit";
        }

        if (existingSession.isPresent()) {
            session = existingSession.get();
            session.setLastUpdated(LocalDateTime.now());
        } else {
            session = UssdSession.builder()
                    .phoneNumber(phoneNumber)
                    .sessionId(sessionId != null ? sessionId : UUID.randomUUID().toString())
                    .menuState("MAIN")
                    .createdAt(LocalDateTime.now())
                    .lastUpdated(LocalDateTime.now())
                    .active(true)
                    .build();
        }

        String response = processMenu(session, userInput.trim());
        ussdSessionRepository.save(session);
        return response;
    }

    private String processMenu(UssdSession session, String input) {
        return switch (session.getMenuState()) {
            case "MAIN" -> processMainMenu(session, input);
            case "POST_JOB" -> processPostJob(session, input);
            case "FIND_JOBS" -> processFindJobs(session, input);
            case "CHECK_STATUS" -> processCheckStatus(session, input);
            case "RENTAL" -> processRental(session, input);
            default -> "END Invalid option. Please try again.";
        };
    }

    private String processMainMenu(UssdSession session, String input) {
        return switch (input) {
            case "1" -> {
                session.setMenuState("POST_JOB");
                session.setContextData("{\"step\":\"cargo_type\"}");
                yield "CON Enter cargo type:\n" +
                        "1. Gold ore\n" +
                        "2. Equipment\n" +
                        "3. Supplies\n" +
                        "4. Other";
            }
            case "2" -> {
                session.setMenuState("FIND_JOBS");
                yield "CON Find nearby jobs:\n" +
                        "Enter your location area code\n" +
                        "(e.g., 233 for Accra, 322 for Kumasi):";
            }
            case "3" -> {
                session.setMenuState("CHECK_STATUS");
                yield "CON Enter your job ID to check status:";
            }
            case "4" -> {
                session.setMenuState("RENTAL");
                yield "CON Equipment rental:\n" +
                        "1. Excavator - 500 GHES/day\n" +
                        "2. Crusher - 300 GHES/day\n" +
                        "3. Truck - 400 GHES/day\n" +
                        "4. Generator - 200 GHES/day\n" +
                        "Select equipment type:";
            }
            case "5" -> "END Thank you for contacting MineHaul support.\n" +
                    "We will call you back at " + session.getPhoneNumber() + " shortly.";
            case "0" -> "END Thank you for using MineHaul. Goodbye!";
            default -> "CON Invalid option.\n" +
                    "1. Post a job\n" +
                    "2. Find jobs\n" +
                    "3. Check status\n" +
                    "4. Rent equipment\n" +
                    "5. Support\n" +
                    "0. Exit";
        };
    }

    private String processPostJob(UssdSession session, String input) {
        // Simplified flow - in production would collect multiple inputs
        session.setActive(false);
        return "END Your job has been submitted successfully!\n" +
                "Job ID: MH-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase() + "\n" +
                "You will receive an SMS when haulers bid on your job.\n" +
                "Thank you for using MineHaul!";
    }

    private String processFindJobs(UssdSession session, String input) {
        session.setActive(false);
        return "END Available jobs in your area:\n" +
                "1. Job MH-ABC123 - Gold ore - 200 GHES\n" +
                "2. Job MH-DEF456 - Equipment - 150 GHES\n" +
                "3. Job MH-GHI789 - Supplies - 100 GHES\n" +
                "Reply with job ID to bid, or dial *123# again." +
                "\n\nThank you for using MineHaul!";
    }

    private String processCheckStatus(UssdSession session, String input) {
        session.setActive(false);
        return "END Job MH-" + input.toUpperCase() + " status:\n" +
                "Status: In Transit\n" +
                "Hauler: Kwame Mensah\n" +
                "Estimated delivery: 2 hours\n" +
                "Track: minehaul.app/track/" + input +
                "\n\nThank you for using MineHaul!";
    }

    private String processRental(UssdSession session, String input) {
        session.setActive(false);
        return "END Equipment rental request submitted!\n" +
                "Booking ID: BR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase() + "\n" +
                "Owner will confirm availability via SMS.\n" +
                "Payment will be held in escrow until delivery.\n\n" +
                "Thank you for using MineHaul!";
    }
}

