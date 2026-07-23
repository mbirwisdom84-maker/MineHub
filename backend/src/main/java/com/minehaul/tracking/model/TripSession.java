package com.minehaul.tracking.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "tripSessions")
public class TripSession {

    @Id
    private String id;

    @Indexed(unique = true)
    private String contractId;

    private String haulerId;

    private String minerId;

    @Builder.Default
    private String status = "ACTIVE"; // ACTIVE, PAUSED, COMPLETED, CANCELLED

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String shareLink; // One-time shareable link

    private List<String> geofenceAlerts;

    private Double startLat;

    private Double startLng;

    private Double endLat;

    private Double endLng;

    private Double totalDistanceKm;

    @CreatedDate
    private LocalDateTime createdAt;
}

