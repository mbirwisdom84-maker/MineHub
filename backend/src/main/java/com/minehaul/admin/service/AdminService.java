package com.minehaul.admin.service;

import com.minehaul.auth.model.User;
import com.minehaul.auth.repository.UserRepository;
import com.minehaul.bid.repository.BidRepository;
import com.minehaul.contract.repository.ContractRepository;
import com.minehaul.job.repository.JobRepository;
import com.minehaul.payment.repository.EscrowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final BidRepository bidRepository;
    private final ContractRepository contractRepository;
    private final EscrowRepository escrowRepository;

    public Map<String, Object> getAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalUsers", userRepository.count());
        analytics.put("totalJobs", jobRepository.count());
        analytics.put("totalBids", bidRepository.count());
        analytics.put("totalContracts", contractRepository.count());
        analytics.put("activeContracts", contractRepository.countByStatus("ACTIVE"));
        analytics.put("heldEscrows", escrowRepository.countByStatus("HELD"));
        analytics.put("releasedEscrows", escrowRepository.countByStatus("RELEASED"));

        // Count by role
        Map<String, Long> usersByRole = new HashMap<>();
        String[] roles = {"MINER", "HAULER", "EQUIPMENT_OWNER", "ADMIN"};
        for (String role : roles) {
            usersByRole.put(role, userRepository.countByRole(role));
        }
        analytics.put("usersByRole", usersByRole);

        return analytics;
    }

    public List<User> getUsersByRole(String role) {
        if (role != null && !role.isEmpty()) {
            return userRepository.findByRole(role.toUpperCase());
        }
        return userRepository.findAll();
    }

    public List<User> getFlaggedUsers() {
        // In production, query for users with fraud flags
        return userRepository.findAll().stream()
                .filter(u -> !u.getVerified())
                .toList();
    }

    public Map<String, Object> getDisputes() {
        // Mock: In production, query a disputes collection
        Map<String, Object> disputes = new HashMap<>();
        disputes.put("openDisputes", contractRepository.countByStatus("DISPUTED"));
        disputes.put("message", "Dispute resolution dashboard - connect to dispute management module");
        return disputes;
    }
}

