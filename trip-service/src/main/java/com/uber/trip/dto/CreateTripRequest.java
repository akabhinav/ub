package com.uber.trip.dto;

import com.uber.common.enums.VehicleType;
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
public class CreateTripRequest {

    @NotNull(message = "Rider ID is required")
    private Long riderId;

    @NotNull(message = "Ride request ID is required")
    private Long rideRequestId;

    @NotNull(message = "Pickup location is required")
    private TripLocation pickupLocation;

    @NotNull(message = "Dropoff location is required")
    private TripLocation dropoffLocation;

    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;

    private BigDecimal estimatedFare;
}
