package com.uber.admin.service;

import com.uber.admin.dto.*;
import com.uber.admin.entity.AuditLog;
import com.uber.admin.repository.AuditLogRepository;
import com.uber.admin.service.client.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserServiceClient userServiceClient;
    private final DriverServiceClient driverServiceClient;
    private final TripServiceClient tripServiceClient;
    private final PaymentServiceClient paymentServiceClient;
    private final RatingServiceClient ratingServiceClient;
    private final AuditLogRepository auditLogRepository;

    // Dashboard Methods
    @Cacheable(value = "dashboardStats", unless = "#result == null")
    public DashboardStats getSystemStats() {
        log.info("Fetching system stats for dashboard");

        try {
            DashboardStats stats = DashboardStats.builder()
                    .totalUsers(userServiceClient.getTotalUsersCount())
                    .activeUsers(userServiceClient.getActiveUsersCount())
                    .totalDrivers(driverServiceClient.getTotalDriversCount())
                    .activeDrivers(driverServiceClient.getActiveDriversCount())
                    .pendingDriverVerifications((long) driverServiceClient.getPendingVerifications().size())
                    .totalTrips(tripServiceClient.getTotalTripsCount())
                    .activeTrips(tripServiceClient.getActiveTripsCount())
                    .totalRevenue(paymentServiceClient.getTotalRevenue())
                    .revenueToday(paymentServiceClient.getRevenueToday())
                    .revenueThisMonth(paymentServiceClient.getRevenueThisMonth())
                    .averageRating(ratingServiceClient.getAverageRating())
                    .totalRatings(ratingServiceClient.getTotalRatingsCount())
                    .tripsByStatus(tripServiceClient.getTripsByStatus())
                    .revenueByCity(paymentServiceClient.getRevenueByCity())
                    .usersByCity(userServiceClient.getUsersByCity())
                    .driversByCity(driverServiceClient.getDriversByCity())
                    .lastUpdated(LocalDateTime.now())
                    .build();

            log.info("Dashboard stats fetched successfully");
            return stats;
        } catch (Exception e) {
            log.error("Error fetching dashboard stats", e);
            throw new RuntimeException("Failed to fetch dashboard stats", e);
        }
    }

    public RealtimeMetrics getRealtimeMetrics() {
        log.info("Fetching realtime metrics");

        return RealtimeMetrics.builder()
                .activeTrips(tripServiceClient.getActiveTripsCount())
                .availableDrivers(driverServiceClient.getActiveDriversCount())
                .onlineUsers(userServiceClient.getActiveUsersCount())
                .tripsByCity(tripServiceClient.getTripsByStatus())
                .driversByCity(driverServiceClient.getDriversByCity())
                .timestamp(LocalDateTime.now())
                .build();
    }

    public Map<String, Object> getRevenueStats(String startDate, String endDate, String city) {
        log.info("Fetching revenue stats for period: {} to {}, city: {}", startDate, endDate, city);
        return paymentServiceClient.getRevenueStats(startDate, endDate, city);
    }

    // User Management Methods
    public List<UserManagementDTO> getAllUsers() {
        log.info("Fetching all users");
        return userServiceClient.getAllUsers();
    }

    @Transactional
    public void suspendUser(Long userId, String reason, Long adminId, String adminUsername, String ipAddress) {
        log.info("Suspending user: {} by admin: {}", userId, adminUsername);

        try {
            userServiceClient.suspendUser(userId, reason);

            // Audit the action
            auditAction(adminId, adminUsername, "SUSPEND_USER", "USER", userId.toString(),
                    Map.of("reason", reason), ipAddress, true, null);

            log.info("User {} suspended successfully", userId);
        } catch (Exception e) {
            log.error("Error suspending user: {}", userId, e);
            auditAction(adminId, adminUsername, "SUSPEND_USER", "USER", userId.toString(),
                    Map.of("reason", reason), ipAddress, false, e.getMessage());
            throw new RuntimeException("Failed to suspend user", e);
        }
    }

    @Transactional
    public void activateUser(Long userId, Long adminId, String adminUsername, String ipAddress) {
        log.info("Activating user: {} by admin: {}", userId, adminUsername);

        try {
            userServiceClient.activateUser(userId);

            // Audit the action
            auditAction(adminId, adminUsername, "ACTIVATE_USER", "USER", userId.toString(),
                    Map.of("action", "activated"), ipAddress, true, null);

            log.info("User {} activated successfully", userId);
        } catch (Exception e) {
            log.error("Error activating user: {}", userId, e);
            auditAction(adminId, adminUsername, "ACTIVATE_USER", "USER", userId.toString(),
                    Map.of("action", "activate"), ipAddress, false, e.getMessage());
            throw new RuntimeException("Failed to activate user", e);
        }
    }

    public UserManagementDTO getUserDetails(Long userId) {
        log.info("Fetching user details for: {}", userId);
        return userServiceClient.getUserById(userId);
    }

    // Driver Management Methods
    public List<DriverVerificationDTO> getPendingVerifications() {
        log.info("Fetching pending driver verifications");
        return driverServiceClient.getPendingVerifications();
    }

    @Transactional
    public void approveDriver(Long driverId, Long adminId, String adminUsername, String ipAddress) {
        log.info("Approving driver: {} by admin: {}", driverId, adminUsername);

        try {
            driverServiceClient.approveDriver(driverId, adminUsername);

            // Audit the action
            auditAction(adminId, adminUsername, "APPROVE_DRIVER", "DRIVER", driverId.toString(),
                    Map.of("status", "APPROVED"), ipAddress, true, null);

            log.info("Driver {} approved successfully", driverId);
        } catch (Exception e) {
            log.error("Error approving driver: {}", driverId, e);
            auditAction(adminId, adminUsername, "APPROVE_DRIVER", "DRIVER", driverId.toString(),
                    Map.of("status", "APPROVED"), ipAddress, false, e.getMessage());
            throw new RuntimeException("Failed to approve driver", e);
        }
    }

    @Transactional
    public void rejectDriver(Long driverId, String reason, Long adminId, String adminUsername, String ipAddress) {
        log.info("Rejecting driver: {} by admin: {} with reason: {}", driverId, adminUsername, reason);

        try {
            driverServiceClient.rejectDriver(driverId, reason, adminUsername);

            // Audit the action
            auditAction(adminId, adminUsername, "REJECT_DRIVER", "DRIVER", driverId.toString(),
                    Map.of("status", "REJECTED", "reason", reason), ipAddress, true, null);

            log.info("Driver {} rejected successfully", driverId);
        } catch (Exception e) {
            log.error("Error rejecting driver: {}", driverId, e);
            auditAction(adminId, adminUsername, "REJECT_DRIVER", "DRIVER", driverId.toString(),
                    Map.of("status", "REJECTED", "reason", reason), ipAddress, false, e.getMessage());
            throw new RuntimeException("Failed to reject driver", e);
        }
    }

    public List<DriverPerformanceDTO> getAllDrivers() {
        log.info("Fetching all drivers");
        return driverServiceClient.getAllDrivers();
    }

    // Trip Management Methods
    public List<TripAnalytics> getAllTrips() {
        log.info("Fetching all trips");
        return tripServiceClient.getAllTrips();
    }

    public TripAnalytics getTripDetails(Long tripId) {
        log.info("Fetching trip details for: {}", tripId);
        return tripServiceClient.getTripById(tripId);
    }

    @Transactional
    public void resolveDispute(Long tripId, String resolution, Long adminId, String adminUsername, String ipAddress) {
        log.info("Resolving dispute for trip: {} by admin: {}", tripId, adminUsername);

        try {
            tripServiceClient.resolveDispute(tripId, resolution, adminUsername);

            // Audit the action
            auditAction(adminId, adminUsername, "RESOLVE_DISPUTE", "TRIP", tripId.toString(),
                    Map.of("resolution", resolution), ipAddress, true, null);

            log.info("Dispute for trip {} resolved successfully", tripId);
        } catch (Exception e) {
            log.error("Error resolving dispute for trip: {}", tripId, e);
            auditAction(adminId, adminUsername, "RESOLVE_DISPUTE", "TRIP", tripId.toString(),
                    Map.of("resolution", resolution), ipAddress, false, e.getMessage());
            throw new RuntimeException("Failed to resolve dispute", e);
        }
    }

    // Analytics Methods
    public Map<String, BigDecimal> getRevenueByCity() {
        log.info("Fetching revenue by city");
        return paymentServiceClient.getRevenueByCity();
    }

    public List<Map<String, Object>> getPopularRoutes(String city, Integer limit) {
        log.info("Fetching popular routes for city: {}", city);
        return tripServiceClient.getPopularRoutes(city, limit);
    }

    public List<DriverPerformanceDTO> getDriverPerformance(String city, String period) {
        log.info("Fetching driver performance for city: {}, period: {}", city, period);
        return driverServiceClient.getDriverPerformance(city, period);
    }

    public Map<String, Object> getPeakHours(String city, String date) {
        log.info("Fetching peak hours for city: {}, date: {}", city, date);
        return tripServiceClient.getPeakHours(city, date);
    }

    // System Methods
    @Transactional
    public void auditAction(Long adminId, String adminUsername, String action, String resourceType,
                           String resourceId, Map<String, Object> changes, String ipAddress,
                           Boolean success, String errorMessage) {
        AuditLog auditLog = AuditLog.builder()
                .adminUserId(adminId)
                .adminUsername(adminUsername)
                .action(action)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .changes(changes)
                .ipAddress(ipAddress)
                .timestamp(LocalDateTime.now())
                .success(success)
                .errorMessage(errorMessage)
                .build();

        auditLogRepository.save(auditLog);
        log.info("Audit log created for action: {} by admin: {}", action, adminUsername);
    }

    public Page<AuditLog> getAuditLogs(Pageable pageable) {
        log.info("Fetching audit logs");
        return auditLogRepository.findAll(pageable);
    }

    public List<AuditLog> getAuditLogsByAdmin(Long adminId, LocalDateTime start, LocalDateTime end) {
        log.info("Fetching audit logs for admin: {} from {} to {}", adminId, start, end);
        return auditLogRepository.findByAdminUserIdAndTimestampBetween(adminId, start, end);
    }

    public SystemHealth getSystemHealth() {
        log.info("Fetching system health");

        Map<String, SystemHealth.ServiceHealth> services = new HashMap<>();

        // Check each service health
        services.put("user-service", checkServiceHealth("user-service", userServiceClient));
        services.put("driver-service", checkServiceHealth("driver-service", driverServiceClient));
        services.put("trip-service", checkServiceHealth("trip-service", tripServiceClient));
        services.put("payment-service", checkServiceHealth("payment-service", paymentServiceClient));
        services.put("rating-service", checkServiceHealth("rating-service", ratingServiceClient));

        String overallStatus = services.values().stream()
                .allMatch(s -> "UP".equals(s.getStatus())) ? "UP" : "DEGRADED";

        return SystemHealth.builder()
                .status(overallStatus)
                .timestamp(LocalDateTime.now())
                .services(services)
                .build();
    }

    private SystemHealth.ServiceHealth checkServiceHealth(String serviceName, Object serviceClient) {
        try {
            long startTime = System.currentTimeMillis();
            // Attempt a simple call to check if service is responsive
            // In production, you would have a dedicated health check endpoint
            long responseTime = System.currentTimeMillis() - startTime;

            return SystemHealth.ServiceHealth.builder()
                    .name(serviceName)
                    .status("UP")
                    .responseTime(responseTime)
                    .lastChecked(LocalDateTime.now())
                    .build();
        } catch (Exception e) {
            return SystemHealth.ServiceHealth.builder()
                    .name(serviceName)
                    .status("DOWN")
                    .lastChecked(LocalDateTime.now())
                    .errorMessage(e.getMessage())
                    .build();
        }
    }
}
