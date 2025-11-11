package com.uber.trip.event;

import com.uber.common.enums.RideStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripEvent {

    private String eventType; // TRIP_CREATED, TRIP_ACCEPTED, DRIVER_ARRIVED, TRIP_STARTED, TRIP_COMPLETED, TRIP_CANCELLED
    private Long tripId;
    private Long riderId;
    private Long driverId;
    private Long rideRequestId;
    private RideStatus status;
    private RideStatus previousStatus;
    private BigDecimal actualFare;
    private BigDecimal distance;
    private Integer duration;
    private String cancellationReason;
    private String cancelledBy;
    private LocalDateTime timestamp;
}
