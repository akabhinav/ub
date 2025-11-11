package com.uber.driver.controller;

import com.uber.common.enums.DriverStatus;
import com.uber.driver.dto.DriverProfileDTO;
import com.uber.driver.dto.DriverRegistrationRequest;
import com.uber.driver.dto.LocationUpdateRequest;
import com.uber.driver.dto.NearbyDriversRequest;
import com.uber.driver.service.DriverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
@Slf4j
public class DriverController {

    private final DriverService driverService;

    /**
     * Register a new driver
     * POST /api/drivers
     */
    @PostMapping
    public ResponseEntity<DriverProfileDTO> registerDriver(@Valid @RequestBody DriverRegistrationRequest request) {
        log.info("Received driver registration request for userId: {}", request.getUserId());
        try {
            DriverProfileDTO driver = driverService.registerDriver(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(driver);
        } catch (IllegalArgumentException e) {
            log.error("Driver registration failed: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Get driver by ID
     * GET /api/drivers/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<DriverProfileDTO> getDriverById(@PathVariable Long id) {
        log.info("Fetching driver with ID: {}", id);
        DriverProfileDTO driver = driverService.getDriverById(id);
        return ResponseEntity.ok(driver);
    }

    /**
     * Update driver status
     * PUT /api/drivers/{id}/status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<DriverProfileDTO> updateDriverStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate) {
        log.info("Updating status for driver {}", id);
        try {
            DriverStatus newStatus = DriverStatus.valueOf(statusUpdate.get("status"));
            DriverProfileDTO driver = driverService.updateDriverStatus(id, newStatus);
            return ResponseEntity.ok(driver);
        } catch (IllegalArgumentException e) {
            log.error("Invalid status update: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Update driver location
     * PUT /api/drivers/{id}/location
     */
    @PutMapping("/{id}/location")
    public ResponseEntity<Void> updateDriverLocation(
            @PathVariable Long id,
            @Valid @RequestBody LocationUpdateRequest request) {
        log.debug("Updating location for driver {}", id);
        try {
            driverService.updateLocation(id, request);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            log.error("Location update failed: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get nearby drivers
     * POST /api/drivers/nearby
     * Using POST instead of GET to allow complex request body
     */
    @PostMapping("/nearby")
    public ResponseEntity<List<DriverProfileDTO>> getNearbyDrivers(
            @Valid @RequestBody NearbyDriversRequest request) {
        log.info("Searching for nearby drivers at ({}, {}) within {} meters",
                request.getLatitude(), request.getLongitude(), request.getRadiusMeters());
        List<DriverProfileDTO> nearbyDrivers = driverService.getNearbyDrivers(request);
        return ResponseEntity.ok(nearbyDrivers);
    }

    /**
     * Get nearby drivers using query parameters (alternative approach)
     * GET /api/drivers/nearby
     */
    @GetMapping("/nearby")
    public ResponseEntity<List<DriverProfileDTO>> getNearbyDriversQueryParams(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "5000") Double radiusMeters,
            @RequestParam(required = false) String vehicleType,
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("Searching for nearby drivers at ({}, {}) within {} meters",
                latitude, longitude, radiusMeters);

        NearbyDriversRequest.NearbyDriversRequestBuilder requestBuilder = NearbyDriversRequest.builder()
                .latitude(latitude)
                .longitude(longitude)
                .radiusMeters(radiusMeters)
                .limit(limit);

        if (vehicleType != null && !vehicleType.isEmpty()) {
            try {
                requestBuilder.vehicleType(com.uber.common.enums.VehicleType.valueOf(vehicleType));
            } catch (IllegalArgumentException e) {
                log.error("Invalid vehicle type: {}", vehicleType);
                return ResponseEntity.badRequest().build();
            }
        }

        List<DriverProfileDTO> nearbyDrivers = driverService.getNearbyDrivers(requestBuilder.build());
        return ResponseEntity.ok(nearbyDrivers);
    }

    /**
     * Get all available drivers
     * GET /api/drivers/available
     */
    @GetMapping("/available")
    public ResponseEntity<List<DriverProfileDTO>> getAvailableDrivers() {
        log.info("Fetching all available drivers");
        List<DriverProfileDTO> drivers = driverService.getAvailableDrivers();
        return ResponseEntity.ok(drivers);
    }

    /**
     * Verify driver (admin operation)
     * PUT /api/drivers/{id}/verify
     */
    @PutMapping("/{id}/verify")
    public ResponseEntity<DriverProfileDTO> verifyDriver(
            @PathVariable Long id,
            @RequestBody Map<String, Long> verificationRequest) {
        log.info("Verifying driver {}", id);
        try {
            Long verifiedBy = verificationRequest.get("verifiedBy");
            if (verifiedBy == null) {
                return ResponseEntity.badRequest().build();
            }
            DriverProfileDTO driver = driverService.verifyDriver(id, verifiedBy);
            return ResponseEntity.ok(driver);
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.error("Driver verification failed: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Verify driver document (admin operation)
     * PUT /api/drivers/documents/{documentId}/verify
     */
    @PutMapping("/documents/{documentId}/verify")
    public ResponseEntity<Void> verifyDocument(
            @PathVariable Long documentId,
            @RequestBody DocumentVerificationRequest request) {
        log.info("Verifying document {}", documentId);
        try {
            driverService.verifyDocument(
                    documentId,
                    request.getVerifiedBy(),
                    request.getApproved(),
                    request.getRejectionReason()
            );
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            log.error("Document verification failed: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get driver statistics (admin operation)
     * GET /api/drivers/statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<DriverService.DriverStatistics> getDriverStatistics() {
        log.info("Fetching driver statistics");
        DriverService.DriverStatistics stats = driverService.getDriverStatistics();
        return ResponseEntity.ok(stats);
    }

    /**
     * Health check endpoint
     * GET /api/drivers/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "driver-service"
        ));
    }

    // Inner class for document verification request
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class DocumentVerificationRequest {
        private Long verifiedBy;
        private Boolean approved;
        private String rejectionReason;
    }
}
