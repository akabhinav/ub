package com.uber.trip.controller;

import com.uber.trip.dto.*;
import com.uber.trip.entity.TripLocation;
import com.uber.trip.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
@Slf4j
public class TripController {

    private final TripService tripService;

    /**
     * Create a new trip
     * POST /api/trips
     */
    @PostMapping
    public ResponseEntity<TripResponse> createTrip(@Valid @RequestBody CreateTripRequest request) {
        log.info("Received request to create trip for rider: {}", request.getRiderId());
        try {
            TripResponse response = tripService.createTrip(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalStateException e) {
            log.error("Error creating trip: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            log.error("Unexpected error creating trip", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Accept trip by driver
     * PUT /api/trips/{id}/accept
     */
    @PutMapping("/{id}/accept")
    public ResponseEntity<TripResponse> acceptTrip(
            @PathVariable Long id,
            @RequestParam Long driverId) {
        log.info("Driver {} accepting trip: {}", driverId, id);
        try {
            TripResponse response = tripService.acceptTrip(id, driverId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Trip not found: {}", id);
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            log.error("Invalid state transition: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            log.error("Unexpected error accepting trip", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Driver arrived at pickup location
     * PUT /api/trips/{id}/arrive
     */
    @PutMapping("/{id}/arrive")
    public ResponseEntity<TripResponse> driverArrived(
            @PathVariable Long id,
            @RequestBody(required = false) TripLocation currentLocation) {
        log.info("Driver arrived at pickup for trip: {}", id);
        try {
            TripResponse response = tripService.driverArrived(id, currentLocation);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Trip not found: {}", id);
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            log.error("Invalid state transition: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            log.error("Unexpected error recording driver arrival", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Start trip
     * PUT /api/trips/{id}/start
     */
    @PutMapping("/{id}/start")
    public ResponseEntity<TripResponse> startTrip(
            @PathVariable Long id,
            @RequestBody(required = false) TripLocation pickupLocation) {
        log.info("Starting trip: {}", id);
        try {
            TripResponse response = tripService.startTrip(id, pickupLocation);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Trip not found: {}", id);
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            log.error("Invalid state transition: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            log.error("Unexpected error starting trip", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Complete trip
     * PUT /api/trips/{id}/complete
     */
    @PutMapping("/{id}/complete")
    public ResponseEntity<TripResponse> completeTrip(
            @PathVariable Long id,
            @RequestBody TripStatusUpdate update) {
        log.info("Completing trip: {}", id);
        try {
            TripResponse response = tripService.completeTrip(id, update);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Trip not found: {}", id);
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            log.error("Invalid state transition: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            log.error("Unexpected error completing trip", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Cancel trip
     * PUT /api/trips/{id}/cancel
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<TripResponse> cancelTrip(
            @PathVariable Long id,
            @RequestBody TripStatusUpdate update) {
        log.info("Cancelling trip: {} by: {}", id, update.getCancelledBy());
        try {
            TripResponse response = tripService.cancelTrip(id, update);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Trip not found or invalid cancellation: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (IllegalStateException e) {
            log.error("Invalid state transition: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            log.error("Unexpected error cancelling trip", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get trip by ID
     * GET /api/trips/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<TripResponse> getTrip(@PathVariable Long id) {
        log.info("Fetching trip: {}", id);
        try {
            TripResponse response = tripService.getTrip(id);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Trip not found: {}", id);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Unexpected error fetching trip", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get trip history for rider
     * GET /api/trips/rider/{riderId}
     */
    @GetMapping("/rider/{riderId}")
    public ResponseEntity<TripHistoryResponse> getRiderTripHistory(@PathVariable Long riderId) {
        log.info("Fetching trip history for rider: {}", riderId);
        try {
            TripHistoryResponse response = tripService.getTripHistory(riderId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Unexpected error fetching rider trip history", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get trip history for driver
     * GET /api/trips/driver/{driverId}
     */
    @GetMapping("/driver/{driverId}")
    public ResponseEntity<TripHistoryResponse> getDriverTripHistory(@PathVariable Long driverId) {
        log.info("Fetching trip history for driver: {}", driverId);
        try {
            TripHistoryResponse response = tripService.getDriverTripHistory(driverId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Unexpected error fetching driver trip history", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get all active trips
     * GET /api/trips/active
     */
    @GetMapping("/active")
    public ResponseEntity<List<TripResponse>> getActiveTrips(
            @RequestParam(required = false) Long riderId,
            @RequestParam(required = false) Long driverId) {
        log.info("Fetching active trips - riderId: {}, driverId: {}", riderId, driverId);
        try {
            List<TripResponse> response;
            if (riderId != null) {
                response = tripService.getActiveTripsByRider(riderId);
            } else if (driverId != null) {
                response = tripService.getActiveTripsByDriver(driverId);
            } else {
                response = tripService.getActiveTrips();
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Unexpected error fetching active trips", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Update trip location (for real-time tracking)
     * PUT /api/trips/{id}/location
     */
    @PutMapping("/{id}/location")
    public ResponseEntity<Void> updateTripLocation(
            @PathVariable Long id,
            @RequestBody TripLocation location) {
        log.debug("Updating location for trip: {}", id);
        try {
            tripService.updateTripLocation(id, location);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            log.error("Trip not found: {}", id);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Unexpected error updating trip location", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
