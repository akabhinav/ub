package com.uber.trip.dto;

import com.uber.common.enums.RideStatus;
import com.uber.common.enums.VehicleType;
import com.uber.trip.entity.TripLocation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripResponse {

    private Long id;
    private Long riderId;
    private Long driverId;
    private Long rideRequestId;
    private TripLocation pickupLocation;
    private TripLocation dropoffLocation;
    private TripLocation actualPickupLocation;
    private TripLocation actualDropoffLocation;
    private RideStatus status;
    private VehicleType vehicleType;

    // Lifecycle timestamps
    private LocalDateTime requestedAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime arrivedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;

    private String cancellationReason;
    private String cancelledBy;

    // Fare and trip details
    private BigDecimal estimatedFare;
    private BigDecimal actualFare;
    private BigDecimal distance;
    private Integer duration;
    private Map<String, Object> route;

    // Audit fields
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
