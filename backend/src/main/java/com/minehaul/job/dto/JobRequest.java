package com.minehaul.job.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class JobRequest {

    @NotNull(message = "Pickup latitude is required")
    private Double pickupLat;

    @NotNull(message = "Pickup longitude is required")
    private Double pickupLng;

    private String pickupAddress;

    private Double dropoffLat;

    private Double dropoffLng;

    private String dropoffAddress;

    @NotBlank(message = "Cargo type is required")
    private String cargoType;

    private String cargoDescription;

    private Double weight;

    private BigDecimal offeredPrice;

    private String preferredVehicleType;

    private LocalDateTime preferredPickupTime;

    private String notes;

    private Boolean requiresVoiceNote;

    // For offline sync
    private String clientId;
}

