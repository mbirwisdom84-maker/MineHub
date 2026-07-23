package com.minehaul.auth.controller;

import com.minehaul.auth.dto.AuthResponse;
import com.minehaul.auth.dto.LoginRequest;
import com.minehaul.auth.dto.RegisterRequest;
import com.minehaul.auth.service.AuthService;
import com.minehaul.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration successful", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @GetMapping("/verify/{userId}")
    public ResponseEntity<ApiResponse<String>> getVerificationStatus(@PathVariable String userId) {
        var user = authService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success(
                "Verification status: " + (user.getVerified() ? "Verified" : "Pending"),
                user.getVerified().toString()));
    }
}

