package com.minehaul.payment.model;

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
@Document(collection = "escrowTransactions")
public class EscrowTransaction {

    @Id
    private String id;

    @Indexed(unique = true)
    private String contractId;

    private BigDecimal amountGhes;

    private String payerId; // Miner

    private String payeeId; // Hauler

    @Builder.Default
    private String status = "HELD"; // HELD, RELEASED, REFUNDED, DISPUTED

    private String hubtelTransactionId; // From Hubtel API

    private String qrCodeData; // QR code for delivery verification

    private String reference;

    @CreatedDate
    private LocalDateTime createdAt;

    private LocalDateTime releasedAt;

    private LocalDateTime updatedAt;
}

