package com.uber.common.event;

import com.uber.common.enums.RideStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideEvent {
    private String eventId;
    private String rideId;
    private String riderId;
    private String driverId;
    private RideStatus status;
    private RideStatus previousStatus;
    private LocalDateTime timestamp;
    private String message;
}
