package com.minehaul.contract.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "contracts")
public class Contract {

    @Id
    private String id;

    @Indexed(unique = true)
    private String jobId;

    @Indexed
    private String haulerId;

    @Indexed
    private String minerId;

    private BigDecimal amountGhes;

    private String termsHash; // Blockchain hash for tamper-proof record

    private String status; // SIGNED, ACTIVE, COMPLETED, DISPUTED, CANCELLED

    private LocalDateTime signedAt;

    private LocalDateTime completedAt;

    private String qrCodeData; // QR code for delivery verification

    @CreatedDate
    private LocalDateTime createdAt;

    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
}

