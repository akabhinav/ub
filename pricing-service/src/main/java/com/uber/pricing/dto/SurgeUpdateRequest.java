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
public class SurgeUpdateRequest {

    @NotNull(message = "Area name is required")
    private String areaName;

    @NotNull(message = "City code is required")
    private String cityCode;

    @NotNull(message = "Active drivers count is required")
    @Positive(message = "Active drivers must be positive")
    private Integer activeDrivers;

    @NotNull(message = "Active rides count is required")
    @Positive(message = "Active rides must be positive")
    private Integer activeRides;

    private double[] coordinates; // [minLon, minLat, maxLon, maxLat]
}
