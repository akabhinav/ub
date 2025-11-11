package com.uber.matching.algorithm;

import com.uber.matching.dto.DriverMatchResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Intelligent Matching Algorithm for selecting the best driver
 * Scoring is based on:
 * 1. Distance to pickup location (40% weight)
 * 2. Driver rating (30% weight)
 * 3. Estimated time to pickup (20% weight)
 * 4. Surge multiplier consideration (10% weight)
 */
@Slf4j
@Component
public class MatchingAlgorithm {

    // Weights for scoring factors
    private static final double DISTANCE_WEIGHT = 0.40;
    private static final double RATING_WEIGHT = 0.30;
    private static final double TIME_WEIGHT = 0.20;
    private static final double SURGE_WEIGHT = 0.10;

    // Maximum values for normalization
    private static final double MAX_DISTANCE_KM = 10.0;
    private static final double MAX_RATING = 5.0;
    private static final double MAX_TIME_MINUTES = 30.0;
    private static final double MAX_SURGE_MULTIPLIER = 3.0;

    /**
     * Select the best driver from available pool based on scoring algorithm
     */
    public Optional<DriverMatchResponse> selectBestDriver(List<DriverMatchResponse> availableDrivers,
                                                          BigDecimal surgeMultiplier) {
        if (availableDrivers == null || availableDrivers.isEmpty()) {
            log.warn("No available drivers to select from");
            return Optional.empty();
        }

        log.info("Evaluating {} available drivers for matching", availableDrivers.size());

        // Calculate score for each driver
        availableDrivers.forEach(driver -> {
            double score = calculateMatchScore(driver, surgeMultiplier);
            driver.setMatchScore(score);
            log.debug("Driver {} score: {}", driver.getDriverId(), score);
        });

        // Select driver with highest score
        Optional<DriverMatchResponse> bestDriver = availableDrivers.stream()
                .max(Comparator.comparingDouble(DriverMatchResponse::getMatchScore));

        bestDriver.ifPresent(driver ->
                log.info("Best driver selected: ID={}, Score={}, Distance={}km, Rating={}",
                        driver.getDriverId(), driver.getMatchScore(),
                        driver.getDistanceToPickupKm(), driver.getRating())
        );

        return bestDriver;
    }

    /**
     * Calculate match score for a driver
     * Higher score is better
     */
    private double calculateMatchScore(DriverMatchResponse driver, BigDecimal surgeMultiplier) {
        // 1. Distance Score (inverse - closer is better)
        double distanceScore = calculateDistanceScore(driver.getDistanceToPickupKm());

        // 2. Rating Score (higher rating is better)
        double ratingScore = calculateRatingScore(driver.getRating());

        // 3. Time Score (inverse - faster arrival is better)
        double timeScore = calculateTimeScore(driver.getEstimatedTimeToPickupMinutes());

        // 4. Surge Score (lower surge preference)
        double surgeScore = calculateSurgeScore(surgeMultiplier);

        // Calculate weighted total score
        double totalScore = (distanceScore * DISTANCE_WEIGHT) +
                           (ratingScore * RATING_WEIGHT) +
                           (timeScore * TIME_WEIGHT) +
                           (surgeScore * SURGE_WEIGHT);

        // Round to 2 decimal places
        return BigDecimal.valueOf(totalScore)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    /**
     * Calculate distance score (0-100)
     * Closer drivers get higher scores
     */
    private double calculateDistanceScore(Double distanceKm) {
        if (distanceKm == null || distanceKm < 0) {
            return 0.0;
        }

        // Normalize distance (0 to MAX_DISTANCE_KM)
        double normalizedDistance = Math.min(distanceKm, MAX_DISTANCE_KM) / MAX_DISTANCE_KM;

        // Inverse score - closer is better
        return (1.0 - normalizedDistance) * 100.0;
    }

    /**
     * Calculate rating score (0-100)
     * Higher ratings get higher scores
     */
    private double calculateRatingScore(BigDecimal rating) {
        if (rating == null) {
            return 50.0; // Default score for drivers without rating
        }

        double ratingValue = rating.doubleValue();

        // Normalize rating (0 to MAX_RATING)
        double normalizedRating = Math.min(ratingValue, MAX_RATING) / MAX_RATING;

        return normalizedRating * 100.0;
    }

    /**
     * Calculate time score (0-100)
     * Faster arrival gets higher scores
     */
    private double calculateTimeScore(Integer estimatedTimeMinutes) {
        if (estimatedTimeMinutes == null || estimatedTimeMinutes < 0) {
            return 0.0;
        }

        // Normalize time (0 to MAX_TIME_MINUTES)
        double normalizedTime = Math.min(estimatedTimeMinutes, MAX_TIME_MINUTES) / MAX_TIME_MINUTES;

        // Inverse score - faster is better
        return (1.0 - normalizedTime) * 100.0;
    }

    /**
     * Calculate surge score (0-100)
     * Lower surge multiplier gets higher preference
     */
    private double calculateSurgeScore(BigDecimal surgeMultiplier) {
        if (surgeMultiplier == null) {
            return 100.0;
        }

        double surgeValue = surgeMultiplier.doubleValue();

        // Normalize surge (1 to MAX_SURGE_MULTIPLIER)
        double normalizedSurge = Math.min(surgeValue, MAX_SURGE_MULTIPLIER) / MAX_SURGE_MULTIPLIER;

        // Inverse score - lower surge is better
        return (1.0 - normalizedSurge) * 100.0;
    }

    /**
     * Calculate Haversine distance between two points
     */
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS_KM = 6371;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    /**
     * Estimate time to reach pickup location
     * Assumes average speed of 40 km/h in city
     */
    public int estimateTimeToPickup(double distanceKm) {
        final double AVERAGE_SPEED_KM_PER_HOUR = 40.0;
        double hours = distanceKm / AVERAGE_SPEED_KM_PER_HOUR;
        return (int) Math.ceil(hours * 60); // Convert to minutes and round up
    }
}
