package com.uber.pricing.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FareEstimateRequest {

    @NotNull(message = "Pickup latitude is required")
    private Double pickupLatitude;

    @NotNull(message = "Pickup longitude is required")
    private Double pickupLongitude;

    @NotNull(message = "Dropoff latitude is required")
    private Double dropoffLatitude;

    @NotNull(message = "Dropoff longitude is required")
    private Double dropoffLongitude;

    @NotNull(message = "Vehicle type is required")
    private String vehicleType;

    @NotNull(message = "City code is required")
    private String cityCode;

    @Positive(message = "Distance must be positive")
    private Double distanceKm;

    @Positive(message = "Duration must be positive")
    private Integer durationMinutes;

    private String promoCode;

    private Boolean includeSurge = true;
}
