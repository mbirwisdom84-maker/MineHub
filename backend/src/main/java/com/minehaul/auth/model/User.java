package com.minehaul.auth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {

    @Id
    private String id;

    @Indexed(unique = true)
    private String phone;

    private String password;

    private String displayName;

    private String ghanaCardHash;

    private String livenessVideoUrl;

    @Builder.Default
    private Boolean verified = false;

    private String role; // MINER, HAULER, EQUIPMENT_OWNER, ADMIN

    private String profileImageUrl;

    private String deviceId;

    @Builder.Default
    private Boolean active = true;

    @CreatedDate
    private LocalDateTime createdAt;

    private LocalDateTime lastLoginAt;
}

