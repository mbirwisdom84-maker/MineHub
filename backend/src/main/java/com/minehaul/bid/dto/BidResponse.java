package com.minehaul.bid.dto;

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
public class BidResponse {
    private String id;
    private String jobId;
    private String haulerId;
    private String haulerPhone;
    private String haulerName;
    private BigDecimal amountGhes;
    private String message;
    private String status;
    private Boolean isWinning;
    private LocalDateTime createdAt;
}

