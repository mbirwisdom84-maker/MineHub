package com.minehaul.admin.controller;

import com.minehaul.admin.service.AdminService;
import com.minehaul.auth.model.User;
import com.minehaul.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAnalytics() {
        Map<String, Object> analytics = adminService.getAnalytics();
        return ResponseEntity.ok(ApiResponse.success("Analytics retrieved", analytics));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> getUsers(
            @RequestParam(required = false) String role) {
        List<User> users = adminService.getUsersByRole(role);
        return ResponseEntity.ok(ApiResponse.success("Users retrieved", users));
    }

    @GetMapping("/users/flagged")
    public ResponseEntity<ApiResponse<List<User>>> getFlaggedUsers() {
        List<User> flaggedUsers = adminService.getFlaggedUsers();
        return ResponseEntity.ok(ApiResponse.success("Flagged users retrieved", flaggedUsers));
    }

    @GetMapping("/disputes")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDisputes() {
        Map<String, Object> disputes = adminService.getDisputes();
        return ResponseEntity.ok(ApiResponse.success("Disputes retrieved", disputes));
    }
}

