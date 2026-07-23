package com.minehaul.equipment.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "equipments")
public class Equipment {

    @Id
    private String id;

    @Indexed
    private String ownerId;

    private String name;

    private String description;

    private String category; // EXCAVATOR, CRUSHER, TRUCK, GENERATOR, PUMP, OTHER

    private BigDecimal dailyRateGhes;

    private String location;

    private Double latitude;

    private Double longitude;

    private String imageUrl;

    @Builder.Default
    private Boolean available = true;

    private String gpsTrackerId; // Optional GPS tracker on equipment

    @Builder.Default
    private Double rating = 0.0;

    @Builder.Default
    private Integer ratingCount = 0;

    @CreatedDate
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

