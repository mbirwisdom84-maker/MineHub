package com.minehaul.contract.service;

import com.minehaul.common.exception.ResourceNotFoundException;
import com.minehaul.contract.event.ContractAcceptedEvent;
import com.minehaul.contract.model.Contract;
import com.minehaul.contract.repository.ContractRepository;
import com.minehaul.payment.model.EscrowTransaction;
import com.minehaul.payment.service.EscrowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContractService {

    private final ContractRepository contractRepository;
    private final EscrowService escrowService;

    @EventListener
    public void handleContractAccepted(ContractAcceptedEvent event) {
        log.info("ContractAcceptedEvent received: jobId={}, haulerId={}", event.getJobId(), event.getHaulerId());

        // Create contract
        String termsRaw = event.getJobId() + "|" + event.getHaulerId() + "|" + event.getMinerId() + "|" + event.getAmountGhes() + "|" + LocalDateTime.now();
        String termsHash = hashTerms(termsRaw);

        Contract contract = Contract.builder()
                .jobId(event.getJobId())
                .haulerId(event.getHaulerId())
                .minerId(event.getMinerId())
                .amountGhes(event.getAmountGhes())
                .termsHash(termsHash)
                .status("SIGNED")
                .signedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        contract = contractRepository.save(contract);

        // Create escrow transaction for this contract
        escrowService.createEscrow(contract.getId(), event.getAmountGhes(), event.getMinerId(), event.getHaulerId());

        log.info("Contract created: {} with escrow", contract.getId());
    }

    public Contract getContractByJobId(String jobId) {
        return contractRepository.findByJobId(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract", "jobId", jobId));
    }

    public Contract getContractById(String contractId) {
        return contractRepository.findById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract", "id", contractId));
    }

    public List<Contract> getContractsByUser(String userId) {
        List<Contract> asMiner = contractRepository.findByMinerIdOrderByCreatedAtDesc(userId);
        List<Contract> asHauler = contractRepository.findByHaulerIdOrderByCreatedAtDesc(userId);
        asMiner.addAll(asHauler);
        return asMiner;
    }

    public Contract updateContractStatus(String contractId, String status) {
        Contract contract = getContractById(contractId);
        contract.setStatus(status);
        contract.setUpdatedAt(LocalDateTime.now());
        if (status.equals("COMPLETED")) {
            contract.setCompletedAt(LocalDateTime.now());
        }
        return contractRepository.save(contract);
    }

    private String hashTerms(String terms) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(terms.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            log.error("SHA-256 not available", e);
            return terms.hashCode() + "";
        }
    }
}

