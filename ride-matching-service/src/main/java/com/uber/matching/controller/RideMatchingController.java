package com.uber.matching.controller;

import com.uber.matching.dto.MatchingResult;
import com.uber.matching.dto.RideMatchRequest;
import com.uber.matching.service.RideMatchingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Ride Matching operations
 */
@Slf4j
@RestController
@RequestMapping("/api/rides/match")
@RequiredArgsConstructor
public class RideMatchingController {

    private final RideMatchingService rideMatchingService;

    /**
     * Request a ride and match with available driver
     * POST /api/rides/match
     */
    @PostMapping
    public ResponseEntity<MatchingResult> matchRide(@Valid @RequestBody RideMatchRequest request) {
        log.info("Received ride match request from rider: {}", request.getRiderId());

        try {
            MatchingResult result = rideMatchingService.requestRide(request);

            // Return appropriate status based on matching result
            if ("MATCHED".equals(result.getStatus())) {
                return ResponseEntity.ok(result);
            } else if ("PENDING".equals(result.getStatus())) {
                return ResponseEntity.status(HttpStatus.ACCEPTED).body(result);
            } else {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(result);
            }

        } catch (Exception e) {
            log.error("Error processing ride match request", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(MatchingResult.builder()
                            .riderId(request.getRiderId())
                            .status("ERROR")
                            .message("An error occurred while processing your request. Please try again.")
                            .build());
        }
    }

    /**
     * Get matching status for a ride request
     * GET /api/rides/match/{requestId}
     */
    @GetMapping("/{requestId}")
    public ResponseEntity<MatchingResult> getMatchingStatus(@PathVariable Long requestId) {
        log.info("Fetching matching status for ride request: {}", requestId);

        try {
            MatchingResult result = rideMatchingService.getMatchingResult(requestId);
            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {
            log.error("Error fetching matching status for request: {}", requestId, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(MatchingResult.builder()
                            .requestId(requestId)
                            .status("NOT_FOUND")
                            .message("Ride request not found")
                            .build());
        } catch (Exception e) {
            log.error("Error fetching matching status", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(MatchingResult.builder()
                            .requestId(requestId)
                            .status("ERROR")
                            .message("An error occurred while fetching the status")
                            .build());
        }
    }

    /**
     * Cancel a ride request
     * DELETE /api/rides/match/{requestId}
     */
    @DeleteMapping("/{requestId}")
    public ResponseEntity<MatchingResult> cancelRideRequest(
            @PathVariable Long requestId,
            @RequestParam(required = false, defaultValue = "Cancelled by rider") String reason) {

        log.info("Cancelling ride request: {} with reason: {}", requestId, reason);

        try {
            MatchingResult result = rideMatchingService.cancelRequest(requestId, reason);
            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {
            log.error("Error cancelling ride request: {}", requestId, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(MatchingResult.builder()
                            .requestId(requestId)
                            .status("NOT_FOUND")
                            .message("Ride request not found")
                            .build());
        } catch (Exception e) {
            log.error("Error cancelling ride request", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(MatchingResult.builder()
                            .requestId(requestId)
                            .status("ERROR")
                            .message("An error occurred while cancelling the request")
                            .build());
        }
    }

    /**
     * Retry matching for a specific ride request
     * POST /api/rides/match/{requestId}/retry
     */
    @PostMapping("/{requestId}/retry")
    public ResponseEntity<String> retryMatching(@PathVariable Long requestId) {
        log.info("Manual retry requested for ride request: {}", requestId);

        try {
            rideMatchingService.retryMatching(requestId);
            return ResponseEntity.accepted().body("Retry initiated for ride request: " + requestId);

        } catch (Exception e) {
            log.error("Error initiating retry for ride request: {}", requestId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error initiating retry for ride request");
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Ride Matching Service is running");
    }
}
