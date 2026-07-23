package com.minehaul.job.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {
    private String id;
    private String minerId;
    private String minerPhone;
    private String pickupAddress;
    private Double pickupLat;
    private Double pickupLng;
    private String dropoffAddress;
    private Double dropoffLat;
    private Double dropoffLng;
    private String cargoType;
    private String cargoDescription;
    private Double weight;
    private BigDecimal offeredPrice;
    private String status;
    private String preferredVehicleType;
    private Integer bidCount;
    private LocalDateTime createdAt;
    private LocalDateTime preferredPickupTime;
    private String voiceNoteUrl;
    private String notes;
}

