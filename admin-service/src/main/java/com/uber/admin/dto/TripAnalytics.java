package com.uber.admin.dto;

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
public class TripAnalytics {

    private Long tripId;
    private Long userId;
    private String userName;
    private Long driverId;
    private String driverName;
    private String pickupLocation;
    private String dropoffLocation;
    private String status;
    private BigDecimal fare;
    private BigDecimal distance;
    private Integer duration;
    private LocalDateTime requestedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String paymentStatus;
    private String paymentMethod;
    private Double userRating;
    private Double driverRating;
    private Boolean hasDispute;
    private String disputeReason;
    private String city;
}
