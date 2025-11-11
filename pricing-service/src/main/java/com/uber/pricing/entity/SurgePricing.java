package com.uber.pricing.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.Polygon;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "surge_pricing", indexes = {
    @Index(name = "idx_calculated_at", columnList = "calculatedAt"),
    @Index(name = "idx_city_code", columnList = "cityCode")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SurgePricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "geometry(Polygon,4326)")
    private Polygon area;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal currentMultiplier;

    @Column(nullable = false, length = 20)
    private String demandLevel; // LOW, MEDIUM, HIGH, VERY_HIGH

    @Column(nullable = false)
    private Integer activeDrivers;

    @Column(nullable = false)
    private Integer activeRides;

    @Column(nullable = false)
    private LocalDateTime calculatedAt;

    @Column(nullable = false, length = 10)
    private String cityCode;

    @Column(length = 100)
    private String areaName; // e.g., "Downtown", "Airport"

    @Column(nullable = false)
    private Boolean active = true;

    @Column
    private LocalDateTime expiresAt; // When this surge data expires

    @Column
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (expiresAt == null) {
            expiresAt = LocalDateTime.now().plusMinutes(5); // Surge expires in 5 minutes
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
