package com.uber.matching.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ride_requests", indexes = {
    @Index(name = "idx_rider_id", columnList = "rider_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_requested_at", columnList = "requested_at"),
    @Index(name = "idx_matched_driver_id", columnList = "matched_driver_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class RideRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rider_id", nullable = false)
    private Long riderId;

    @Column(name = "pickup_lat", nullable = false)
    private Double pickupLat;

    @Column(name = "pickup_lon", nullable = false)
    private Double pickupLon;

    @Column(name = "dropoff_lat", nullable = false)
    private Double dropoffLat;

    @Column(name = "dropoff_lon", nullable = false)
    private Double dropoffLon;

    @Column(name = "vehicle_type", nullable = false, length = 50)
    private String vehicleType;

    @CreatedDate
    @Column(name = "requested_at", nullable = false, updatable = false)
    private LocalDateTime requestedAt;

    @Column(name = "matched_at")
    private LocalDateTime matchedAt;

    @Column(name = "matched_driver_id")
    private Long matchedDriverId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RideRequestStatus status;

    @Column(name = "max_wait_time")
    private Integer maxWaitTime; // in seconds

    @Column(name = "estimated_fare", precision = 10, scale = 2)
    private BigDecimal estimatedFare;

    @Column(name = "surge_multiplier", precision = 3, scale = 2)
    private BigDecimal surgeMultiplier;

    @Column(name = "retry_count")
    private Integer retryCount;

    @Column(name = "pickup_address", length = 500)
    private String pickupAddress;

    @Column(name = "dropoff_address", length = 500)
    private String dropoffAddress;

    @Column(name = "estimated_distance_km", precision = 10, scale = 2)
    private BigDecimal estimatedDistanceKm;

    @Column(name = "estimated_duration_minutes")
    private Integer estimatedDurationMinutes;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;

    @PrePersist
    protected void onCreate() {
        if (status == null) {
            status = RideRequestStatus.PENDING;
        }
        if (retryCount == null) {
            retryCount = 0;
        }
        if (maxWaitTime == null) {
            maxWaitTime = 300; // default 5 minutes
        }
        if (surgeMultiplier == null) {
            surgeMultiplier = BigDecimal.ONE;
        }
    }

    public enum RideRequestStatus {
        PENDING,
        MATCHED,
        EXPIRED,
        CANCELLED
    }
}
