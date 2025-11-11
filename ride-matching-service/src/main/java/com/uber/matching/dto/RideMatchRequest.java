package com.uber.matching.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideMatchRequest {

    @NotNull(message = "Rider ID is required")
    private Long riderId;

    @NotNull(message = "Pickup latitude is required")
    private Double pickupLat;

    @NotNull(message = "Pickup longitude is required")
    private Double pickupLon;

    @NotNull(message = "Dropoff latitude is required")
    private Double dropoffLat;

    @NotNull(message = "Dropoff longitude is required")
    private Double dropoffLon;

    @NotNull(message = "Vehicle type is required")
    private String vehicleType;

    private String pickupAddress;

    private String dropoffAddress;

    @Positive(message = "Max wait time must be positive")
    private Integer maxWaitTime; // in seconds, default will be set if null

    private BigDecimal surgeMultiplier; // will be calculated if not provided

    private BigDecimal estimatedFare; // will be calculated if not provided
}
