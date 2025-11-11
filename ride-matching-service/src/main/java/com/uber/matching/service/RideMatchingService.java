package com.uber.matching.service;

import com.uber.matching.algorithm.MatchingAlgorithm;
import com.uber.matching.dto.*;
import com.uber.matching.entity.RideRequest;
import com.uber.matching.entity.RideRequest.RideRequestStatus;
import com.uber.matching.repository.RideRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class RideMatchingService {

    private final RideRequestRepository rideRequestRepository;
    private final MatchingAlgorithm matchingAlgorithm;
    private final WebClient webClient;
    private final RedissonClient redissonClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String LOCK_PREFIX = "driver:lock:";
    private static final String RIDE_MATCHED_TOPIC = "ride.matched";
    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final double DEFAULT_SEARCH_RADIUS_KM = 5.0;

    /**
     * Request a new ride and attempt to match with available drivers
     */
    @Transactional
    public MatchingResult requestRide(RideMatchRequest request) {
        log.info("Processing ride request for rider: {}", request.getRiderId());

        // Check if rider already has a pending request
        Optional<RideRequest> existingRequest = rideRequestRepository
                .findByRiderIdAndStatus(request.getRiderId(), RideRequestStatus.PENDING);

        if (existingRequest.isPresent()) {
            log.warn("Rider {} already has a pending request", request.getRiderId());
            return buildMatchingResult(existingRequest.get(), "You already have a pending ride request");
        }

        // Create new ride request
        RideRequest rideRequest = createRideRequest(request);
        rideRequest = rideRequestRepository.save(rideRequest);
        log.info("Created ride request with ID: {}", rideRequest.getId());

        // Attempt to find and assign a driver
        return findAndAssignDriver(rideRequest);
    }

    /**
     * Find best driver from available pool and assign
     */
    @Transactional
    public MatchingResult findAndAssignDriver(RideRequest rideRequest) {
        log.info("Finding best driver for ride request: {}", rideRequest.getId());

        // Find nearby available drivers
        List<DriverMatchResponse> availableDrivers = findNearbyDrivers(
                rideRequest.getPickupLat(),
                rideRequest.getPickupLon(),
                rideRequest.getVehicleType(),
                DEFAULT_SEARCH_RADIUS_KM
        );

        if (availableDrivers.isEmpty()) {
            log.warn("No available drivers found for ride request: {}", rideRequest.getId());
            return buildMatchingResult(rideRequest, "No drivers available at the moment. Retrying...");
        }

        // Calculate distance and time for each driver
        enrichDriverData(rideRequest, availableDrivers);

        // Use matching algorithm to select best driver
        Optional<DriverMatchResponse> bestDriver = matchingAlgorithm.selectBestDriver(
                availableDrivers,
                rideRequest.getSurgeMultiplier()
        );

        if (bestDriver.isEmpty()) {
            log.warn("No suitable driver found for ride request: {}", rideRequest.getId());
            return buildMatchingResult(rideRequest, "No suitable driver found. Retrying...");
        }

        // Assign driver with distributed lock
        return assignDriver(rideRequest, bestDriver.get());
    }

    /**
     * Assign driver to ride request with distributed locking to prevent double-assignment
     */
    @Transactional
    public MatchingResult assignDriver(RideRequest rideRequest, DriverMatchResponse driver) {
        String lockKey = LOCK_PREFIX + driver.getDriverId();
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // Try to acquire lock with timeout (5 seconds wait, 10 seconds lock duration)
            boolean isLocked = lock.tryLock(5, 10, TimeUnit.SECONDS);

            if (!isLocked) {
                log.warn("Could not acquire lock for driver: {}", driver.getDriverId());
                return buildMatchingResult(rideRequest, "Driver is being assigned to another ride. Finding alternative...");
            }

            log.info("Acquired lock for driver: {}", driver.getDriverId());

            // Check if driver is still available (might have been assigned in the meantime)
            if (!isDriverAvailable(driver.getDriverId())) {
                log.warn("Driver {} is no longer available", driver.getDriverId());
                return buildMatchingResult(rideRequest, "Driver became unavailable. Finding alternative...");
            }

            // Assign driver to ride request
            rideRequest.setMatchedDriverId(driver.getDriverId());
            rideRequest.setStatus(RideRequestStatus.MATCHED);
            rideRequest.setMatchedAt(LocalDateTime.now());
            rideRequest = rideRequestRepository.save(rideRequest);

            log.info("Successfully matched ride request {} with driver {}",
                    rideRequest.getId(), driver.getDriverId());

            // Publish ride matched event to Kafka
            publishRideMatchedEvent(rideRequest, driver);

            // Build success result
            return MatchingResult.builder()
                    .requestId(rideRequest.getId())
                    .riderId(rideRequest.getRiderId())
                    .matchedDriverId(driver.getDriverId())
                    .driverName(driver.getDriverName())
                    .vehicleNumber(driver.getVehicleNumber())
                    .vehicleType(driver.getVehicleType())
                    .driverRating(driver.getRating())
                    .pickupLat(rideRequest.getPickupLat())
                    .pickupLon(rideRequest.getPickupLon())
                    .dropoffLat(rideRequest.getDropoffLat())
                    .dropoffLon(rideRequest.getDropoffLon())
                    .pickupAddress(rideRequest.getPickupAddress())
                    .dropoffAddress(rideRequest.getDropoffAddress())
                    .status(rideRequest.getStatus().name())
                    .requestedAt(rideRequest.getRequestedAt())
                    .matchedAt(rideRequest.getMatchedAt())
                    .estimatedFare(rideRequest.getEstimatedFare())
                    .distanceToPickupKm(driver.getDistanceToPickupKm())
                    .estimatedTimeToPickupMinutes(driver.getEstimatedTimeToPickupMinutes())
                    .matchScore(driver.getMatchScore())
                    .surgeMultiplier(rideRequest.getSurgeMultiplier())
                    .message("Ride matched successfully! Driver is on the way.")
                    .build();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Thread interrupted while acquiring lock for driver: {}", driver.getDriverId(), e);
            return buildMatchingResult(rideRequest, "Error while assigning driver. Please try again.");
        } catch (Exception e) {
            log.error("Error assigning driver to ride request: {}", rideRequest.getId(), e);
            return buildMatchingResult(rideRequest, "Error while assigning driver. Please try again.");
        } finally {
            // Always release the lock
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("Released lock for driver: {}", driver.getDriverId());
            }
        }
    }

    /**
     * Cancel ride request
     */
    @Transactional
    public MatchingResult cancelRequest(Long requestId, String reason) {
        log.info("Cancelling ride request: {}", requestId);

        RideRequest rideRequest = rideRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Ride request not found"));

        if (rideRequest.getStatus() == RideRequestStatus.CANCELLED ||
            rideRequest.getStatus() == RideRequestStatus.EXPIRED) {
            return buildMatchingResult(rideRequest, "Ride request already cancelled or expired");
        }

        rideRequest.setStatus(RideRequestStatus.CANCELLED);
        rideRequest.setCancellationReason(reason);
        rideRequest = rideRequestRepository.save(rideRequest);

        log.info("Cancelled ride request: {}", requestId);

        return buildMatchingResult(rideRequest, "Ride request cancelled successfully");
    }

    /**
     * Retry matching for pending requests
     */
    @Async
    @Transactional
    public void retryMatching(Long requestId) {
        log.info("Retrying matching for ride request: {}", requestId);

        Optional<RideRequest> optionalRequest = rideRequestRepository.findById(requestId);
        if (optionalRequest.isEmpty()) {
            log.warn("Ride request not found: {}", requestId);
            return;
        }

        RideRequest rideRequest = optionalRequest.get();

        if (rideRequest.getStatus() != RideRequestStatus.PENDING) {
            log.info("Ride request {} is not pending, skipping retry", requestId);
            return;
        }

        if (rideRequest.getRetryCount() >= MAX_RETRY_ATTEMPTS) {
            log.warn("Max retry attempts reached for ride request: {}", requestId);
            rideRequest.setStatus(RideRequestStatus.EXPIRED);
            rideRequestRepository.save(rideRequest);
            return;
        }

        rideRequest.setRetryCount(rideRequest.getRetryCount() + 1);
        rideRequestRepository.save(rideRequest);

        findAndAssignDriver(rideRequest);
    }

    /**
     * Get ride request by ID
     */
    public MatchingResult getMatchingResult(Long requestId) {
        RideRequest rideRequest = rideRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Ride request not found"));

        return buildMatchingResult(rideRequest, null);
    }

    /**
     * Find nearby drivers by calling Location Service
     */
    private List<DriverMatchResponse> findNearbyDrivers(Double lat, Double lon,
                                                       String vehicleType, Double radiusKm) {
        try {
            log.info("Fetching nearby drivers at location ({}, {}) with radius {}km",
                    lat, lon, radiusKm);

            NearbyDriversRequest request = NearbyDriversRequest.builder()
                    .latitude(lat)
                    .longitude(lon)
                    .radiusKm(radiusKm)
                    .vehicleType(vehicleType)
                    .limit(20)
                    .build();

            List<DriverMatchResponse> drivers = webClient.post()
                    .uri("http://location-service/api/location/drivers/nearby")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToFlux(DriverMatchResponse.class)
                    .collectList()
                    .block();

            log.info("Found {} nearby drivers", drivers != null ? drivers.size() : 0);
            return drivers != null ? drivers : List.of();

        } catch (Exception e) {
            log.error("Error fetching nearby drivers from Location Service", e);
            return List.of();
        }
    }

    /**
     * Enrich driver data with distance and time calculations
     */
    private void enrichDriverData(RideRequest rideRequest, List<DriverMatchResponse> drivers) {
        drivers.forEach(driver -> {
            double distance = matchingAlgorithm.calculateDistance(
                    rideRequest.getPickupLat(),
                    rideRequest.getPickupLon(),
                    driver.getCurrentLat(),
                    driver.getCurrentLon()
            );
            driver.setDistanceToPickupKm(distance);
            driver.setEstimatedTimeToPickupMinutes(
                    matchingAlgorithm.estimateTimeToPickup(distance)
            );
            driver.setSurgeMultiplier(rideRequest.getSurgeMultiplier());
        });
    }

    /**
     * Check if driver is still available
     */
    private boolean isDriverAvailable(Long driverId) {
        try {
            Boolean isAvailable = webClient.get()
                    .uri("http://location-service/api/location/drivers/{driverId}/available", driverId)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block();

            return Boolean.TRUE.equals(isAvailable);
        } catch (Exception e) {
            log.error("Error checking driver availability", e);
            return false;
        }
    }

    /**
     * Publish ride matched event to Kafka
     */
    private void publishRideMatchedEvent(RideRequest rideRequest, DriverMatchResponse driver) {
        try {
            MatchingResult result = buildMatchingResult(rideRequest, "Ride matched successfully");
            kafkaTemplate.send(RIDE_MATCHED_TOPIC, rideRequest.getId().toString(), result);
            log.info("Published ride matched event for request: {}", rideRequest.getId());
        } catch (Exception e) {
            log.error("Error publishing ride matched event", e);
        }
    }

    /**
     * Create ride request entity from DTO
     */
    private RideRequest createRideRequest(RideMatchRequest request) {
        return RideRequest.builder()
                .riderId(request.getRiderId())
                .pickupLat(request.getPickupLat())
                .pickupLon(request.getPickupLon())
                .dropoffLat(request.getDropoffLat())
                .dropoffLon(request.getDropoffLon())
                .vehicleType(request.getVehicleType())
                .pickupAddress(request.getPickupAddress())
                .dropoffAddress(request.getDropoffAddress())
                .maxWaitTime(request.getMaxWaitTime() != null ? request.getMaxWaitTime() : 300)
                .estimatedFare(request.getEstimatedFare())
                .surgeMultiplier(request.getSurgeMultiplier() != null ?
                        request.getSurgeMultiplier() : BigDecimal.ONE)
                .status(RideRequestStatus.PENDING)
                .retryCount(0)
                .build();
    }

    /**
     * Build matching result from ride request
     */
    private MatchingResult buildMatchingResult(RideRequest rideRequest, String message) {
        return MatchingResult.builder()
                .requestId(rideRequest.getId())
                .riderId(rideRequest.getRiderId())
                .matchedDriverId(rideRequest.getMatchedDriverId())
                .pickupLat(rideRequest.getPickupLat())
                .pickupLon(rideRequest.getPickupLon())
                .dropoffLat(rideRequest.getDropoffLat())
                .dropoffLon(rideRequest.getDropoffLon())
                .pickupAddress(rideRequest.getPickupAddress())
                .dropoffAddress(rideRequest.getDropoffAddress())
                .status(rideRequest.getStatus().name())
                .requestedAt(rideRequest.getRequestedAt())
                .matchedAt(rideRequest.getMatchedAt())
                .estimatedFare(rideRequest.getEstimatedFare())
                .surgeMultiplier(rideRequest.getSurgeMultiplier())
                .message(message)
                .build();
    }

    /**
     * Scheduled task to expire old pending requests
     */
    @Scheduled(fixedDelay = 60000) // Run every minute
    @Transactional
    public void expirePendingRequests() {
        LocalDateTime expiryTime = LocalDateTime.now().minusMinutes(10);
        List<RideRequest> expiredRequests = rideRequestRepository.findExpiredRequests(
                RideRequestStatus.PENDING, expiryTime);

        if (!expiredRequests.isEmpty()) {
            log.info("Expiring {} pending requests", expiredRequests.size());
            expiredRequests.forEach(request -> {
                request.setStatus(RideRequestStatus.EXPIRED);
            });
            rideRequestRepository.saveAll(expiredRequests);
        }
    }
}
