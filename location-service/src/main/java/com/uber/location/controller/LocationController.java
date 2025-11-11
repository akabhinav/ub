package com.uber.location.controller;

import com.uber.location.dto.LocationHistoryResponse;
import com.uber.location.dto.LocationResponse;
import com.uber.location.dto.LocationUpdateRequest;
import com.uber.location.dto.NearbyDriversResponse;
import com.uber.location.service.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
@Slf4j
public class LocationController {

    private final LocationService locationService;

    /**
     * Update user location
     * POST /api/locations/update
     */
    @PostMapping("/update")
    public ResponseEntity<LocationResponse> updateLocation(
            @Valid @RequestBody LocationUpdateRequest request
    ) {
        log.info("Received location update request for user: {}", request.getUserId());

        LocationResponse response = locationService.updateLocation(request);

        return ResponseEntity.ok(response);
    }

    /**
     * Batch update locations (for high-frequency updates)
     * POST /api/locations/batch-update
     */
    @PostMapping("/batch-update")
    public ResponseEntity<List<LocationResponse>> batchUpdateLocations(
            @Valid @RequestBody List<LocationUpdateRequest> requests
    ) {
        log.info("Received batch location update request for {} users", requests.size());

        List<LocationResponse> responses = requests.stream()
                .map(locationService::updateLocation)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get location history for a user
     * GET /api/locations/history/{userId}
     */
    @GetMapping("/history/{userId}")
    public ResponseEntity<LocationHistoryResponse> getLocationHistory(
            @PathVariable String userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(required = false, defaultValue = "100") Integer limit
    ) {
        log.info("Fetching location history for user: {}", userId);

        // Default to last 24 hours if not specified
        LocalDateTime start = startTime != null ? startTime : LocalDateTime.now().minusDays(1);
        LocalDateTime end = endTime != null ? endTime : LocalDateTime.now();

        LocationHistoryResponse response = locationService.getLocationHistory(userId, start, end, limit);

        return ResponseEntity.ok(response);
    }

    /**
     * Get nearby drivers
     * GET /api/locations/nearby
     */
    @GetMapping("/nearby")
    public ResponseEntity<NearbyDriversResponse> getNearbyDrivers(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(required = false, defaultValue = "5000") Double radiusMeters,
            @RequestParam(required = false, defaultValue = "50") Integer limit
    ) {
        log.info("Finding nearby drivers at [{}, {}] within {} meters", latitude, longitude, radiusMeters);

        NearbyDriversResponse response = locationService.getNearbyDrivers(
                latitude,
                longitude,
                radiusMeters,
                limit
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Get current driver location
     * GET /api/locations/driver/{driverId}
     */
    @GetMapping("/driver/{driverId}")
    public ResponseEntity<LocationResponse> getDriverLocation(@PathVariable String driverId) {
        log.info("Fetching current location for driver: {}", driverId);

        return locationService.getDriverLocation(driverId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get current rider location
     * GET /api/locations/rider/{riderId}
     */
    @GetMapping("/rider/{riderId}")
    public ResponseEntity<LocationResponse> getRiderLocation(@PathVariable String riderId) {
        log.info("Fetching current location for rider: {}", riderId);

        return locationService.getRiderLocation(riderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Track ride location history
     * GET /api/locations/ride/{rideId}
     */
    @GetMapping("/ride/{rideId}")
    public ResponseEntity<LocationHistoryResponse> trackRide(@PathVariable String rideId) {
        log.info("Tracking ride: {}", rideId);

        LocationHistoryResponse response = locationService.trackRide(rideId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get locations for multiple users (batch request)
     * POST /api/locations/batch
     */
    @PostMapping("/batch")
    public ResponseEntity<List<LocationResponse>> getLocationsForUsers(
            @RequestBody List<String> userIds
    ) {
        log.info("Fetching locations for {} users", userIds.size());

        List<LocationResponse> responses = locationService.getLocationsForUsers(userIds);

        return ResponseEntity.ok(responses);
    }

    /**
     * Health check endpoint
     * GET /api/locations/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Location Service is running");
    }
}
