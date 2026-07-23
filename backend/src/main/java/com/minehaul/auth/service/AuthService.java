package com.minehaul.auth.service;

import com.minehaul.auth.dto.AuthResponse;
import com.minehaul.auth.dto.LoginRequest;
import com.minehaul.auth.dto.RegisterRequest;
import com.minehaul.auth.model.User;
import com.minehaul.auth.repository.UserRepository;
import com.minehaul.common.exception.BadRequestException;
import com.minehaul.common.exception.ResourceNotFoundException;
import com.minehaul.common.util.JwtUtil;
import com.minehaul.common.util.PhoneUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse register(RegisterRequest request) {
        String normalizedPhone = PhoneUtil.normalizePhone(request.getPhone());

        // Check if phone already registered
        if (userRepository.existsByPhone(normalizedPhone)) {
            throw new BadRequestException("Phone number already registered");
        }

        // Validate role
        String role = request.getRole().toUpperCase();
        if (!role.equals("MINER") && !role.equals("HAULER") && !role.equals("EQUIPMENT_OWNER")) {
            throw new BadRequestException("Invalid role. Must be MINER, HAULER, or EQUIPMENT_OWNER");
        }

        // Create user
        User user = User.builder()
                .phone(normalizedPhone)
                .password(passwordEncoder.encode(request.getPassword()))
                .displayName(request.getDisplayName() != null ? request.getDisplayName() : "User")
                .role(role)
                .verified(false)
                .active(true)
                .deviceId(request.getDeviceId())
                .createdAt(LocalDateTime.now())
                .build();

        // Hash Ghana card if provided
        if (request.getGhanaCardNumber() != null && !request.getGhanaCardNumber().isEmpty()) {
            user.setGhanaCardHash(passwordEncoder.encode(request.getGhanaCardNumber()));
        }

        user = userRepository.save(user);

        // Generate JWT
        String token = jwtUtil.generateToken(user.getId(), user.getPhone(), user.getRole());

        log.info("User registered successfully: {} with role: {}", normalizedPhone, role);

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .phone(user.getPhone())
                .role(user.getRole())
                .displayName(user.getDisplayName())
                .verified(user.getVerified())
                .message("Registration successful. Please complete identity verification.")
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedPhone = PhoneUtil.normalizePhone(request.getPhone());

        User user = userRepository.findByPhone(normalizedPhone)
                .orElseThrow(() -> new BadRequestException("Invalid phone number or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Invalid phone number or password");
        }

        if (!user.getActive()) {
            throw new BadRequestException("Account is deactivated. Contact support.");
        }

        // Update last login
        user.setLastLoginAt(LocalDateTime.now());
        if (request.getDeviceId() != null) {
            user.setDeviceId(request.getDeviceId());
        }
        userRepository.save(user);

        // Generate JWT
        String token = jwtUtil.generateToken(user.getId(), user.getPhone(), user.getRole());

        log.info("User logged in successfully: {}", normalizedPhone);

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .phone(user.getPhone())
                .role(user.getRole())
                .displayName(user.getDisplayName())
                .verified(user.getVerified())
                .message("Login successful")
                .build();
    }

    public User getUserById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    public User updateVerificationStatus(String userId, boolean verified) {
        User user = getUserById(userId);
        user.setVerified(verified);
        return userRepository.save(user);
    }
}

