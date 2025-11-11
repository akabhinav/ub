package com.uber.common.dto;

import com.uber.common.enums.RideStatus;
import com.uber.common.enums.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideDTO {
    private String rideId;
    private String riderId;
    private String driverId;
    private LocationDTO pickupLocation;
    private LocationDTO dropoffLocation;
    private VehicleType vehicleType;
    private RideStatus status;
    private Double estimatedFare;
    private Double actualFare;
    private Double distance;
    private Integer estimatedDuration;
    private LocalDateTime requestedAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String cancellationReason;
}
