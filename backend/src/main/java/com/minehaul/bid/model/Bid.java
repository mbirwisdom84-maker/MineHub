package com.minehaul.bid.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "bids")
@CompoundIndex(name = "job_hauler_idx", def = "{'jobId': 1, 'haulerId': 1}", unique = true)
public class Bid {

    @Id
    private String id;

    @Indexed
    private String jobId;

    @Indexed
    private String haulerId;

    private String haulerPhone;

    private String haulerName;

    private BigDecimal amountGhes;

    private String message;

    @Builder.Default
    private String status = "PENDING"; // PENDING, ACCEPTED, REJECTED, WITHDRAWN

    @Builder.Default
    private Boolean isWinning = false;

    @CreatedDate
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

