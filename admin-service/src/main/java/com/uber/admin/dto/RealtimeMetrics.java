package com.uber.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RealtimeMetrics {

    private Long activeTrips;
    private Long availableDrivers;
    private Long onlineUsers;
    private Long requestsPerMinute;
    private Double averageWaitTime;
    private Double averageTripDuration;
    private Map<String, Long> tripsByCity;
    private Map<String, Long> driversByCity;
    private Map<String, Double> surgeMultiplier;
    private Long pendingRequests;
    private Long cancelledTripsLastHour;
    private Double systemLoad;
    private Long activeAdmins;
    private LocalDateTime timestamp;
}
