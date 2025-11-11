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
public class DriverPerformanceDTO {

    private Long driverId;
    private String driverName;
    private String email;
    private String phoneNumber;
    private String city;
    private Integer totalTrips;
    private Integer completedTrips;
    private Integer cancelledTrips;
    private Double cancellationRate;
    private BigDecimal totalEarnings;
    private BigDecimal averageEarnings;
    private Double averageRating;
    private Integer totalRatings;
    private Integer onlineHours;
    private Double acceptanceRate;
    private Double averageResponseTime;
    private Integer complaintCount;
    private String status;
    private LocalDateTime lastActiveAt;
    private LocalDateTime joinedAt;
}
