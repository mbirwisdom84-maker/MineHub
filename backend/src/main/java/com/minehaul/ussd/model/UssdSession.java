package com.minehaul.ussd.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "ussdSessions")
public class UssdSession {

    @Id
    private String id;

    @Indexed
    private String phoneNumber;

    private String sessionId;

    @Builder.Default
    private String menuState = "MAIN"; // MAIN, POST_JOB, FIND_JOBS, CHECK_STATUS, RENTAL

    private String contextData; // JSON string for current operation state

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime lastUpdated;

    @Builder.Default
    private Boolean active = true;
}

