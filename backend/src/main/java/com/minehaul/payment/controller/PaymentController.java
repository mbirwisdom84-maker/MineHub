package com.minehaul.payment.controller;

import com.minehaul.common.dto.ApiResponse;
import com.minehaul.payment.model.EscrowTransaction;
import com.minehaul.payment.service.EscrowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/escrow")
@RequiredArgsConstructor
public class PaymentController {

    private final EscrowService escrowService;

    @PostMapping("/{contractId}/release")
    public ResponseEntity<ApiResponse<EscrowTransaction>> releasePayment(
            @PathVariable String contractId,
            Authentication authentication) {
        String userId = authentication.getPrincipal().toString();
        EscrowTransaction escrow = escrowService.releasePayment(contractId, userId);
        return ResponseEntity.ok(ApiResponse.success("Payment released successfully", escrow));
    }

    @GetMapping("/{contractId}")
    public ResponseEntity<ApiResponse<EscrowTransaction>> getEscrowStatus(@PathVariable String contractId) {
        EscrowTransaction escrow = escrowService.getEscrowByContractId(contractId);
        return ResponseEntity.ok(ApiResponse.success("Escrow status retrieved", escrow));
    }
}

