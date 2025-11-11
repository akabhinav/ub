package com.uber.trip.dto;

import com.uber.trip.entity.TripLocation;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripStatusUpdate {

    @NotNull(message = "Trip ID is required")
    private Long tripId;

    private Long driverId;

    private TripLocation currentLocation;

    private String cancellationReason;

    private String cancelledBy; // RIDER, DRIVER, SYSTEM

    private BigDecimal actualFare;

    private BigDecimal distance;

    private Integer duration;
}
