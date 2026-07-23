package com.minehaul.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^(\\+233|0)\\d{9}$", message = "Invalid Ghana phone number")
    private String phone;

    @NotBlank(message = "Password is required")
    private String password;

    private String displayName;

    @NotBlank(message = "Role is required")
    private String role; // MINER, HAULER, EQUIPMENT_OWNER

    private String ghanaCardNumber;

    private String deviceId;
}

