package com.minehaul.payment.service;

import com.minehaul.common.exception.BadRequestException;
import com.minehaul.common.exception.ResourceNotFoundException;
import com.minehaul.payment.model.EscrowTransaction;
import com.minehaul.payment.repository.EscrowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EscrowService {

    private final EscrowRepository escrowRepository;

    public EscrowTransaction createEscrow(String contractId, BigDecimal amount, String payerId, String payeeId) {
        // Mock: In production, this would call Hubtel API to hold payment
        EscrowTransaction escrow = EscrowTransaction.builder()
                .contractId(contractId)
                .amountGhes(amount)
                .payerId(payerId)
                .payeeId(payeeId)
                .status("HELD")
                .hubtelTransactionId("HUBTEL_MOCK_" + UUID.randomUUID().toString().substring(0, 8))
                .reference("ESC-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        escrow = escrowRepository.save(escrow);
        log.info("Escrow created: {} for contract: {} amount: {} GHES", escrow.getId(), contractId, amount);
        return escrow;
    }

    public EscrowTransaction releasePayment(String contractId, String userId) {
        EscrowTransaction escrow = escrowRepository.findByContractId(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Escrow", "contractId", contractId));

        if (!escrow.getPayerId().equals(userId)) {
            throw new BadRequestException("Only the payer (miner) can release payment");
        }

        if (!escrow.getStatus().equals("HELD")) {
            throw new BadRequestException("Escrow is not in HELD status");
        }

        // Mock: In production, this would call Hubtel API to transfer money
        escrow.setStatus("RELEASED");
        escrow.setReleasedAt(LocalDateTime.now());
        escrow.setUpdatedAt(LocalDateTime.now());
        escrow = escrowRepository.save(escrow);

        log.info("Payment released for contract: {} amount: {} GHES", contractId, escrow.getAmountGhes());
        return escrow;
    }

    public EscrowTransaction refundPayment(String contractId) {
        EscrowTransaction escrow = escrowRepository.findByContractId(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Escrow", "contractId", contractId));

        if (!escrow.getStatus().equals("HELD")) {
            throw new BadRequestException("Can only refund HELD escrows");
        }

        escrow.setStatus("REFUNDED");
        escrow.setUpdatedAt(LocalDateTime.now());
        escrow = escrowRepository.save(escrow);

        log.info("Payment refunded for contract: {}", contractId);
        return escrow;
    }

    public EscrowTransaction getEscrowByContractId(String contractId) {
        return escrowRepository.findByContractId(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Escrow", "contractId", contractId));
    }
}

