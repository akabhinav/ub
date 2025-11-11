package com.uber.admin.dto;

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
public class DashboardStats {

    private Long totalUsers;
    private Long activeUsers;
    private Long newUsersToday;
    private Long totalDrivers;
    private Long activeDrivers;
    private Long pendingDriverVerifications;
    private Long totalTrips;
    private Long activeTrips;
    private Long completedTripsToday;
    private BigDecimal totalRevenue;
    private BigDecimal revenueToday;
    private BigDecimal revenueThisMonth;
    private Double averageRating;
    private Long totalRatings;
    private Long pendingDisputes;
    private Long systemAlerts;
    private Map<String, Long> tripsByStatus;
    private Map<String, BigDecimal> revenueByCity;
    private Map<String, Long> usersByCity;
    private Map<String, Long> driversByCity;
    private LocalDateTime lastUpdated;
}
