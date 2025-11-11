package com.uber.location.listener;

import com.uber.location.model.LocationUpdate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Optional Kafka listener for consuming location updates
 * Can be used for analytics, ML processing, etc.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class LocationUpdateListener {

    /**
     * Listen to location updates topic
     * This can be used for downstream processing like:
     * - Real-time analytics
     * - ML model inference
     * - Fraud detection
     * - Traffic pattern analysis
     */
    @KafkaListener(topics = "location-updates", groupId = "location-analytics-group")
    public void handleLocationUpdate(LocationUpdate locationUpdate) {
        log.debug("Received location update from Kafka for user: {}", locationUpdate.getUserId());

        try {
            // Process location update for analytics
            processLocationAnalytics(locationUpdate);
        } catch (Exception e) {
            log.error("Error processing location update for analytics", e);
        }
    }

    private void processLocationAnalytics(LocationUpdate locationUpdate) {
        // Implement analytics logic here:
        // - Track driver behavior patterns
        // - Analyze traffic conditions
        // - Detect anomalies
        // - Generate heatmaps
        // - Calculate ETA improvements

        log.debug("Processing analytics for location update: {}", locationUpdate.getId());
    }
}
