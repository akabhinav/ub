package com.uber.matching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverMatchResponse {

    private Long driverId;

    private String driverName;

    private Double currentLat;

    private Double currentLon;

    private String vehicleType;

    private String vehicleNumber;

    private BigDecimal rating;

    private Integer totalRides;

    private String status; // AVAILABLE, BUSY, OFFLINE

    private Double distanceToPickupKm;

    private Integer estimatedTimeToPickupMinutes;

    private Double matchScore; // Calculated by matching algorithm

    private BigDecimal surgeMultiplier;
}
