package com.uber.matching.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uber.matching.entity.RideRequest;
import com.uber.matching.entity.RideRequest.RideRequestStatus;
import com.uber.matching.repository.RideRequestRepository;
import com.uber.matching.service.RideMatchingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Kafka consumer for driver status changes
 * Listens to driver status updates (AVAILABLE, BUSY, OFFLINE)
 * Triggers re-matching when drivers become available
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DriverStatusConsumer {

    private final ObjectMapper objectMapper;
    private final RideMatchingService rideMatchingService;
    private final RideRequestRepository rideRequestRepository;

    @KafkaListener(
            topics = "${kafka.topics.driver-status-change}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeDriverStatusChange(String message) {
        try {
            log.debug("Received driver status change: {}", message);

            Map<String, Object> statusChange = objectMapper.readValue(message, Map.class);
            Long driverId = ((Number) statusChange.get("driverId")).longValue();
            String oldStatus = (String) statusChange.get("oldStatus");
            String newStatus = (String) statusChange.get("newStatus");
            String vehicleType = (String) statusChange.get("vehicleType");

            log.info("Driver {} status changed: {} -> {}", driverId, oldStatus, newStatus);

            processDriverStatusChange(driverId, oldStatus, newStatus, vehicleType);

        } catch (Exception e) {
            log.error("Error processing driver status change", e);
        }
    }

    private void processDriverStatusChange(Long driverId, String oldStatus,
                                          String newStatus, String vehicleType) {
        // When a driver becomes available, try to match pending requests
        if ("AVAILABLE".equals(newStatus) && !"AVAILABLE".equals(oldStatus)) {
            log.info("Driver {} became available, checking for pending requests", driverId);
            retryPendingRequests(vehicleType);
        }

        // When a driver goes offline, check if they had any matched rides
        if ("OFFLINE".equals(newStatus)) {
            log.info("Driver {} went offline, checking for assigned rides", driverId);
            handleDriverOffline(driverId);
        }
    }

    /**
     * Retry matching for pending requests when new drivers become available
     */
    private void retryPendingRequests(String vehicleType) {
        try {
            List<RideRequest> pendingRequests = rideRequestRepository
                    .findByStatus(RideRequestStatus.PENDING);

            // Filter by vehicle type if specified
            pendingRequests.stream()
                    .filter(request -> vehicleType == null ||
                            vehicleType.equals(request.getVehicleType()))
                    .limit(5) // Process max 5 at a time to avoid overwhelming the system
                    .forEach(request -> {
                        log.info("Retrying matching for ride request: {}", request.getId());
                        rideMatchingService.retryMatching(request.getId());
                    });

        } catch (Exception e) {
            log.error("Error retrying pending requests", e);
        }
    }

    /**
     * Handle driver going offline - unassign if they had matched rides
     */
    private void handleDriverOffline(Long driverId) {
        try {
            rideRequestRepository.findByMatchedDriverIdAndStatus(driverId, RideRequestStatus.MATCHED)
                    .ifPresent(rideRequest -> {
                        log.warn("Driver {} went offline with matched ride {}, unmarching",
                                driverId, rideRequest.getId());

                        // Reset the ride request to pending and try to find another driver
                        rideRequest.setMatchedDriverId(null);
                        rideRequest.setStatus(RideRequestStatus.PENDING);
                        rideRequest.setMatchedAt(null);
                        rideRequestRepository.save(rideRequest);

                        // Retry matching
                        rideMatchingService.retryMatching(rideRequest.getId());
                    });

        } catch (Exception e) {
            log.error("Error handling driver offline", e);
        }
    }
}
