package com.uber.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchingResult {

    private Long requestId;

    private Long riderId;

    private Long matchedDriverId;

    private String driverName;

    private String vehicleNumber;

    private String vehicleType;

    private BigDecimal driverRating;

    private Double pickupLat;

    private Double pickupLon;

    private Double dropoffLat;

    private Double dropoffLon;

    private String pickupAddress;

    private String dropoffAddress;

    private String status; // PENDING, MATCHED, EXPIRED, CANCELLED

    private LocalDateTime requestedAt;

    private LocalDateTime matchedAt;

    private BigDecimal estimatedFare;

    private Double distanceToPickupKm;

    private Integer estimatedTimeToPickupMinutes;

    private Double matchScore;

    private BigDecimal surgeMultiplier;

    private String message;
}
