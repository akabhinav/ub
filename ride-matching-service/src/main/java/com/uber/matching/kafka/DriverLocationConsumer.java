package com.uber.matching.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Kafka consumer for driver location updates
 * Listens to driver location changes and can trigger re-matching if needed
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DriverLocationConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${kafka.topics.driver-location-update}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeDriverLocationUpdate(String message) {
        try {
            log.debug("Received driver location update: {}", message);

            Map<String, Object> locationUpdate = objectMapper.readValue(message, Map.class);
            Long driverId = ((Number) locationUpdate.get("driverId")).longValue();
            Double latitude = ((Number) locationUpdate.get("latitude")).doubleValue();
            Double longitude = ((Number) locationUpdate.get("longitude")).doubleValue();
            String status = (String) locationUpdate.get("status");

            log.info("Driver {} location updated: ({}, {}) - Status: {}",
                    driverId, latitude, longitude, status);

            // Update driver location in cache or trigger re-matching for pending requests
            processDriverLocationUpdate(driverId, latitude, longitude, status);

        } catch (Exception e) {
            log.error("Error processing driver location update", e);
        }
    }

    private void processDriverLocationUpdate(Long driverId, Double latitude,
                                            Double longitude, String status) {
        // This can be used to:
        // 1. Update driver location in local cache
        // 2. Trigger re-matching for pending requests if new drivers become available
        // 3. Track driver movements for analytics

        log.debug("Processing location update for driver: {}", driverId);

        // TODO: Implement caching and re-matching logic if needed
        // For now, we rely on periodic retry mechanism in RideMatchingService
    }
}
