package com.uber.driver.entity;

import com.uber.common.enums.DriverStatus;
import com.uber.common.enums.VehicleType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.locationtech.jts.geom.Point;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "drivers", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_vehicle_type", columnList = "vehicle_type"),
    @Index(name = "idx_status_vehicle_type", columnList = "status,vehicle_type"),
    @Index(name = "idx_license_number", columnList = "license_number", unique = true),
    @Index(name = "idx_vehicle_plate", columnList = "vehicle_plate", unique = true),
    @Index(name = "idx_is_verified", columnList = "is_verified"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "license_number", nullable = false, unique = true, length = 50)
    private String licenseNumber;

    @Column(name = "license_expiry", nullable = false)
    private LocalDate licenseExpiry;

    @Column(name = "vehicle_id", length = 50)
    private String vehicleId;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, length = 20)
    private VehicleType vehicleType;

    @Column(name = "vehicle_model", nullable = false, length = 100)
    private String vehicleModel;

    @Column(name = "vehicle_plate", nullable = false, unique = true, length = 20)
    private String vehiclePlate;

    @Column(name = "vehicle_year", nullable = false)
    private Integer vehicleYear;

    @Column(name = "vehicle_color", nullable = false, length = 30)
    private String vehicleColor;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private DriverStatus status = DriverStatus.OFFLINE;

    @Column(name = "rating", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal rating = BigDecimal.ZERO;

    @Column(name = "total_trips", nullable = false)
    @Builder.Default
    private Long totalTrips = 0L;

    @Column(name = "is_verified", nullable = false)
    @Builder.Default
    private Boolean isVerified = false;

    @OneToMany(mappedBy = "driver", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<DriverDocument> documents = new ArrayList<>();

    @Column(name = "bank_account_info", columnDefinition = "TEXT")
    private String bankAccountInfo;

    // Geospatial location using PostGIS Point type
    @Column(name = "current_location", columnDefinition = "geometry(Point,4326)")
    private Point currentLocation;

    // Separate latitude and longitude for easier access and indexing
    @Column(name = "current_latitude", precision = 10, scale = 8)
    private Double currentLatitude;

    @Column(name = "current_longitude", precision = 11, scale = 8)
    private Double currentLongitude;

    @Column(name = "last_location_update")
    private LocalDateTime lastLocationUpdate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Helper method to add document
    public void addDocument(DriverDocument document) {
        documents.add(document);
        document.setDriver(this);
    }

    // Helper method to remove document
    public void removeDocument(DriverDocument document) {
        documents.remove(document);
        document.setDriver(null);
    }
}
