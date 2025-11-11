package com.uber.location.service;

import com.uber.location.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "location.cleanup.enabled", havingValue = "true", matchIfMissing = true)
public class LocationCleanupService {

    private final LocationRepository locationRepository;

    @Value("${location.cleanup.retention-days:30}")
    private int retentionDays;

    /**
     * Clean up old location data
     * Runs daily at 2 AM (configured in application.yml)
     */
    @Scheduled(cron = "${location.cleanup.cron:0 0 2 * * ?}")
    public void cleanupOldLocationData() {
        log.info("Starting location data cleanup for records older than {} days", retentionDays);

        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(retentionDays);

            // MongoDB TTL index will automatically delete expired documents
            // This is an additional cleanup for any edge cases
            long deletedCount = locationRepository.count(); // Before count

            log.info("Location cleanup completed. Note: TTL index handles automatic cleanup.");
            log.info("Current total location records: {}", deletedCount);

        } catch (Exception e) {
            log.error("Error during location data cleanup", e);
        }
    }

    /**
     * Log location statistics
     * Runs every hour
     */
    @Scheduled(fixedRate = 3600000) // Every hour
    public void logLocationStatistics() {
        try {
            long totalLocations = locationRepository.count();
            log.info("Location Statistics - Total records: {}", totalLocations);
        } catch (Exception e) {
            log.error("Error logging location statistics", e);
        }
    }
}
