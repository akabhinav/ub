package com.uber.admin.controller;

import com.uber.admin.dto.*;
import com.uber.admin.entity.AuditLog;
import com.uber.admin.service.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final AdminService adminService;

    // Dashboard Endpoints
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'ANALYST')")
    public ResponseEntity<DashboardStats> getDashboard() {
        log.info("GET /api/admin/dashboard - Fetching dashboard stats");
        DashboardStats stats = adminService.getSystemStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/dashboard/realtime")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'ANALYST')")
    public ResponseEntity<RealtimeMetrics> getRealtimeMetrics() {
        log.info("GET /api/admin/dashboard/realtime - Fetching realtime metrics");
        RealtimeMetrics metrics = adminService.getRealtimeMetrics();
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/dashboard/revenue")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'ANALYST')")
    public ResponseEntity<Map<String, Object>> getRevenueStats(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) String city) {
        log.info("GET /api/admin/dashboard/revenue - Fetching revenue stats");
        Map<String, Object> stats = adminService.getRevenueStats(startDate, endDate, city);
        return ResponseEntity.ok(stats);
    }

    // User Management Endpoints
    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'SUPPORT', 'MODERATOR')")
    public ResponseEntity<List<UserManagementDTO>> getAllUsers() {
        log.info("GET /api/admin/users - Fetching all users");
        List<UserManagementDTO> users = adminService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'SUPPORT', 'MODERATOR')")
    public ResponseEntity<UserManagementDTO> getUserDetails(@PathVariable Long id) {
        log.info("GET /api/admin/users/{} - Fetching user details", id);
        UserManagementDTO user = adminService.getUserDetails(id);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/users/{id}/suspend")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MODERATOR')")
    public ResponseEntity<Map<String, String>> suspendUser(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        log.info("PUT /api/admin/users/{}/suspend - Suspending user", id);

        String reason = request.get("reason");
        Long adminId = getAdminIdFromRequest(httpRequest);
        String adminUsername = getAdminUsernameFromRequest(httpRequest);
        String ipAddress = getClientIpAddress(httpRequest);

        adminService.suspendUser(id, reason, adminId, adminUsername, ipAddress);
        return ResponseEntity.ok(Map.of("message", "User suspended successfully"));
    }

    @PutMapping("/users/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MODERATOR')")
    public ResponseEntity<Map<String, String>> activateUser(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        log.info("PUT /api/admin/users/{}/activate - Activating user", id);

        Long adminId = getAdminIdFromRequest(httpRequest);
        String adminUsername = getAdminUsernameFromRequest(httpRequest);
        String ipAddress = getClientIpAddress(httpRequest);

        adminService.activateUser(id, adminId, adminUsername, ipAddress);
        return ResponseEntity.ok(Map.of("message", "User activated successfully"));
    }

    // Driver Management Endpoints
    @GetMapping("/drivers")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'SUPPORT')")
    public ResponseEntity<List<DriverPerformanceDTO>> getAllDrivers() {
        log.info("GET /api/admin/drivers - Fetching all drivers");
        List<DriverPerformanceDTO> drivers = adminService.getAllDrivers();
        return ResponseEntity.ok(drivers);
    }

    @GetMapping("/drivers/pending")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<List<DriverVerificationDTO>> getPendingVerifications() {
        log.info("GET /api/admin/drivers/pending - Fetching pending driver verifications");
        List<DriverVerificationDTO> drivers = adminService.getPendingVerifications();
        return ResponseEntity.ok(drivers);
    }

    @PutMapping("/drivers/{id}/verify")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<Map<String, String>> verifyDriver(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        log.info("PUT /api/admin/drivers/{}/verify - Verifying driver", id);

        String status = request.get("status");
        Long adminId = getAdminIdFromRequest(httpRequest);
        String adminUsername = getAdminUsernameFromRequest(httpRequest);
        String ipAddress = getClientIpAddress(httpRequest);

        if ("APPROVED".equals(status)) {
            adminService.approveDriver(id, adminId, adminUsername, ipAddress);
            return ResponseEntity.ok(Map.of("message", "Driver approved successfully"));
        } else if ("REJECTED".equals(status)) {
            String reason = request.get("reason");
            adminService.rejectDriver(id, reason, adminId, adminUsername, ipAddress);
            return ResponseEntity.ok(Map.of("message", "Driver rejected successfully"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid status"));
        }
    }

    // Trip Management Endpoints
    @GetMapping("/trips")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'SUPPORT', 'ANALYST')")
    public ResponseEntity<List<TripAnalytics>> getAllTrips() {
        log.info("GET /api/admin/trips - Fetching all trips");
        List<TripAnalytics> trips = adminService.getAllTrips();
        return ResponseEntity.ok(trips);
    }

    @GetMapping("/trips/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'SUPPORT', 'ANALYST')")
    public ResponseEntity<TripAnalytics> getTripDetails(@PathVariable Long id) {
        log.info("GET /api/admin/trips/{} - Fetching trip details", id);
        TripAnalytics trip = adminService.getTripDetails(id);
        return ResponseEntity.ok(trip);
    }

    @PutMapping("/trips/{id}/dispute/resolve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'SUPPORT')")
    public ResponseEntity<Map<String, String>> resolveDispute(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        log.info("PUT /api/admin/trips/{}/dispute/resolve - Resolving dispute", id);

        String resolution = request.get("resolution");
        Long adminId = getAdminIdFromRequest(httpRequest);
        String adminUsername = getAdminUsernameFromRequest(httpRequest);
        String ipAddress = getClientIpAddress(httpRequest);

        adminService.resolveDispute(id, resolution, adminId, adminUsername, ipAddress);
        return ResponseEntity.ok(Map.of("message", "Dispute resolved successfully"));
    }

    // Analytics Endpoints
    @GetMapping("/analytics/revenue-by-city")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'ANALYST')")
    public ResponseEntity<Map<String, ?>> getRevenueByCity() {
        log.info("GET /api/admin/analytics/revenue-by-city - Fetching revenue by city");
        Map<String, ?> revenue = adminService.getRevenueByCity();
        return ResponseEntity.ok(revenue);
    }

    @GetMapping("/analytics/popular-routes")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'ANALYST')")
    public ResponseEntity<List<Map<String, Object>>> getPopularRoutes(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("GET /api/admin/analytics/popular-routes - Fetching popular routes");
        List<Map<String, Object>> routes = adminService.getPopularRoutes(city, limit);
        return ResponseEntity.ok(routes);
    }

    @GetMapping("/analytics/driver-performance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'ANALYST')")
    public ResponseEntity<List<DriverPerformanceDTO>> getDriverPerformance(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "month") String period) {
        log.info("GET /api/admin/analytics/driver-performance - Fetching driver performance");
        List<DriverPerformanceDTO> performance = adminService.getDriverPerformance(city, period);
        return ResponseEntity.ok(performance);
    }

    @GetMapping("/analytics/peak-hours")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'ANALYST')")
    public ResponseEntity<Map<String, Object>> getPeakHours(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String date) {
        log.info("GET /api/admin/analytics/peak-hours - Fetching peak hours");
        Map<String, Object> peakHours = adminService.getPeakHours(city, date);
        return ResponseEntity.ok(peakHours);
    }

    // Audit Log Endpoints
    @GetMapping("/audit-logs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<Page<AuditLog>> getAuditLogs(Pageable pageable) {
        log.info("GET /api/admin/audit-logs - Fetching audit logs");
        Page<AuditLog> logs = adminService.getAuditLogs(pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/audit-logs/admin/{adminId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<List<AuditLog>> getAuditLogsByAdmin(
            @PathVariable Long adminId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        log.info("GET /api/admin/audit-logs/admin/{} - Fetching audit logs for admin", adminId);
        LocalDateTime start = LocalDateTime.parse(startDate);
        LocalDateTime end = LocalDateTime.parse(endDate);
        List<AuditLog> logs = adminService.getAuditLogsByAdmin(adminId, start, end);
        return ResponseEntity.ok(logs);
    }

    // System Health Endpoint
    @GetMapping("/system/health")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<SystemHealth> getSystemHealth() {
        log.info("GET /api/admin/system/health - Fetching system health");
        SystemHealth health = adminService.getSystemHealth();
        return ResponseEntity.ok(health);
    }

    // Helper methods to extract admin info from request
    private Long getAdminIdFromRequest(HttpServletRequest request) {
        // In production, extract from JWT token or session
        String adminId = request.getHeader("X-Admin-Id");
        return adminId != null ? Long.parseLong(adminId) : 1L;
    }

    private String getAdminUsernameFromRequest(HttpServletRequest request) {
        // In production, extract from JWT token or session
        String username = request.getHeader("X-Admin-Username");
        return username != null ? username : "admin";
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
}
