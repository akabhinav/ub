package com.uber.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RevenueReport {

    private BigDecimal totalRevenue;
    private BigDecimal totalDriverEarnings;
    private BigDecimal platformCommission;
    private Long totalTrips;
    private BigDecimal averageFare;
    private LocalDateTime periodStart;
    private LocalDateTime periodEnd;
    private Map<String, BigDecimal> revenueByCity;
    private Map<String, BigDecimal> revenueByDay;
    private Map<String, BigDecimal> revenueByPaymentMethod;
    private List<TopDriver> topDrivers;
    private List<TopRoute> topRoutes;
    private BigDecimal cashCollected;
    private BigDecimal onlinePayments;
    private BigDecimal refunds;
    private BigDecimal cancellationCharges;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopDriver {
        private Long driverId;
        private String driverName;
        private BigDecimal earnings;
        private Long trips;
        private Double rating;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopRoute {
        private String route;
        private Long tripCount;
        private BigDecimal revenue;
        private BigDecimal averageFare;
    }
}
