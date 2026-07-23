package com.minehaul.equipment.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "rentalBookings")
public class RentalBooking {

    @Id
    private String id;

    @Indexed
    private String equipmentId;

    @Indexed
    private String renterId;

    @Indexed
    private String ownerId;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal totalAmountGhes;

    private String escrowId; // Reference to escrow transaction

    @Builder.Default
    private String status = "PENDING"; // PENDING, APPROVED, ACTIVE, COMPLETED, CANCELLED, DISPUTED

    private String notes;

    @CreatedDate
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

