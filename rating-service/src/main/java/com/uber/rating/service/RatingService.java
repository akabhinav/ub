package com.uber.rating.service;

import com.uber.rating.dto.*;
import com.uber.rating.entity.AggregatedRating;
import com.uber.rating.entity.Rating;
import com.uber.rating.repository.AggregatedRatingRepository;
import com.uber.rating.repository.RatingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RatingService {

    private final RatingRepository ratingRepository;
    private final AggregatedRatingRepository aggregatedRatingRepository;
    private final KafkaTemplate<String, RatingUpdateEvent> kafkaTemplate;

    private static final String RATING_UPDATE_TOPIC = "rating-updates";

    @Transactional
    @CacheEvict(value = "aggregatedRatings", key = "#request.ratedUserId + '_' + #request.ratedUserType")
    public RatingResponse submitRating(SubmitRatingRequest request) {
        log.info("Submitting rating for trip: {}", request.getTripId());

        // Prevent duplicate ratings for the same trip
        if (ratingRepository.existsByTripId(request.getTripId())) {
            throw new IllegalArgumentException("Rating already exists for this trip");
        }

        // Validate rating values
        validateRating(request.getOverallRating());
        if (request.getCleanlinessRating() != null) {
            validateRating(request.getCleanlinessRating());
        }
        if (request.getDrivingRating() != null) {
            validateRating(request.getDrivingRating());
        }
        if (request.getPunctualityRating() != null) {
            validateRating(request.getPunctualityRating());
        }
        if (request.getCommunicationRating() != null) {
            validateRating(request.getCommunicationRating());
        }

        // Create rating entity
        Rating rating = new Rating();
        rating.setTripId(request.getTripId());
        rating.setRaterId(request.getRaterId());
        rating.setRatedUserId(request.getRatedUserId());
        rating.setRatedUserType(request.getRatedUserType());
        rating.setOverallRating(request.getOverallRating());
        rating.setCleanlinessRating(request.getCleanlinessRating());
        rating.setDrivingRating(request.getDrivingRating());
        rating.setPunctualityRating(request.getPunctualityRating());
        rating.setCommunicationRating(request.getCommunicationRating());
        rating.setComment(request.getComment());
        rating.setTags(request.getTags() != null ? request.getTags() : new ArrayList<>());
        rating.setHelpful(0);
        rating.setFlagged(false);

        Rating savedRating = ratingRepository.save(rating);
        log.info("Rating saved with ID: {}", savedRating.getId());

        // Update aggregated rating
        updateAggregatedRating(request.getRatedUserId(), request.getRatedUserType());

        return RatingResponse.fromEntity(savedRating);
    }

    @Transactional(readOnly = true)
    public Page<RatingResponse> getRatingsForUser(Long userId, Rating.UserType userType, Pageable pageable) {
        log.info("Fetching ratings for user: {} of type: {}", userId, userType);
        Page<Rating> ratings = ratingRepository.findByRatedUserIdAndRatedUserType(userId, userType, pageable);
        return ratings.map(RatingResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Optional<RatingResponse> getRatingByTrip(Long tripId) {
        log.info("Fetching rating for trip: {}", tripId);
        return ratingRepository.findByTripId(tripId)
                .map(RatingResponse::fromEntity);
    }

    @Transactional
    @CacheEvict(value = "aggregatedRatings", key = "#userId + '_' + #userType")
    public void updateAggregatedRating(Long userId, Rating.UserType userType) {
        log.info("Updating aggregated rating for user: {} of type: {}", userId, userType);

        List<Rating> ratings = ratingRepository.findByRatedUserIdAndRatedUserType(userId, userType);

        if (ratings.isEmpty()) {
            log.info("No ratings found for user: {}", userId);
            return;
        }

        // Calculate average rating with weighted approach
        double averageRating = calculateWeightedAverage(ratings);

        // Count ratings by star
        long fiveStarCount = ratings.stream().filter(r -> r.getOverallRating() == 5).count();
        long fourStarCount = ratings.stream().filter(r -> r.getOverallRating() == 4).count();
        long threeStarCount = ratings.stream().filter(r -> r.getOverallRating() == 3).count();
        long twoStarCount = ratings.stream().filter(r -> r.getOverallRating() == 2).count();
        long oneStarCount = ratings.stream().filter(r -> r.getOverallRating() == 1).count();

        // Find or create aggregated rating
        AggregatedRating aggregatedRating = aggregatedRatingRepository
                .findByUserIdAndUserType(userId, userType)
                .orElse(new AggregatedRating());

        aggregatedRating.setUserId(userId);
        aggregatedRating.setUserType(userType);
        aggregatedRating.setAverageRating(averageRating);
        aggregatedRating.setTotalRatings((long) ratings.size());
        aggregatedRating.setFiveStarCount(fiveStarCount);
        aggregatedRating.setFourStarCount(fourStarCount);
        aggregatedRating.setThreeStarCount(threeStarCount);
        aggregatedRating.setTwoStarCount(twoStarCount);
        aggregatedRating.setOneStarCount(oneStarCount);
        aggregatedRating.setLastCalculatedAt(LocalDateTime.now());

        aggregatedRatingRepository.save(aggregatedRating);
        log.info("Aggregated rating updated for user: {} with average: {}", userId, averageRating);

        // Publish rating update event to Kafka
        publishRatingUpdateEvent(userId, userType, averageRating, (long) ratings.size());
    }

    @Transactional
    public RatingResponse flagRating(Long ratingId, String flagReason) {
        log.info("Flagging rating: {} with reason: {}", ratingId, flagReason);

        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new NoSuchElementException("Rating not found with ID: " + ratingId));

        rating.setFlagged(true);
        rating.setFlagReason(flagReason);

        Rating updatedRating = ratingRepository.save(rating);
        log.info("Rating {} flagged successfully", ratingId);

        return RatingResponse.fromEntity(updatedRating);
    }

    @Transactional
    public RatingResponse markAsHelpful(Long ratingId) {
        log.info("Marking rating as helpful: {}", ratingId);

        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new NoSuchElementException("Rating not found with ID: " + ratingId));

        rating.setHelpful(rating.getHelpful() + 1);

        Rating updatedRating = ratingRepository.save(rating);
        log.info("Rating {} marked as helpful, total: {}", ratingId, updatedRating.getHelpful());

        return RatingResponse.fromEntity(updatedRating);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "topDrivers", key = "#pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<AggregatedRatingDTO> getTopRatedDrivers(Pageable pageable) {
        log.info("Fetching top rated drivers");
        Page<AggregatedRating> topDrivers = aggregatedRatingRepository
                .findTopRatedUsers(Rating.UserType.DRIVER, pageable);
        return topDrivers.map(AggregatedRatingDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "aggregatedRatings", key = "#userId + '_' + #userType")
    public Optional<AggregatedRatingDTO> getAggregatedRating(Long userId, Rating.UserType userType) {
        log.info("Fetching aggregated rating for user: {} of type: {}", userId, userType);
        return aggregatedRatingRepository.findByUserIdAndUserType(userId, userType)
                .map(AggregatedRatingDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public RatingStatistics calculateDetailedStats(Long userId, Rating.UserType userType) {
        log.info("Calculating detailed statistics for user: {} of type: {}", userId, userType);

        List<Rating> ratings = ratingRepository.findByRatedUserIdAndRatedUserType(userId, userType);

        if (ratings.isEmpty()) {
            return new RatingStatistics(0.0, 0.0, 0.0, 0.0, 0.0, 0L, new HashMap<>(), new HashMap<>());
        }

        // Calculate averages for each category
        double avgOverall = ratings.stream()
                .mapToInt(Rating::getOverallRating)
                .average()
                .orElse(0.0);

        double avgCleanliness = ratings.stream()
                .filter(r -> r.getCleanlinessRating() != null)
                .mapToInt(Rating::getCleanlinessRating)
                .average()
                .orElse(0.0);

        double avgDriving = ratings.stream()
                .filter(r -> r.getDrivingRating() != null)
                .mapToInt(Rating::getDrivingRating)
                .average()
                .orElse(0.0);

        double avgPunctuality = ratings.stream()
                .filter(r -> r.getPunctualityRating() != null)
                .mapToInt(Rating::getPunctualityRating)
                .average()
                .orElse(0.0);

        double avgCommunication = ratings.stream()
                .filter(r -> r.getCommunicationRating() != null)
                .mapToInt(Rating::getCommunicationRating)
                .average()
                .orElse(0.0);

        // Calculate rating distribution
        Map<Integer, Long> ratingDistribution = ratings.stream()
                .collect(Collectors.groupingBy(Rating::getOverallRating, Collectors.counting()));

        // Calculate tag frequency
        Map<String, Long> tagFrequency = ratings.stream()
                .flatMap(r -> r.getTags().stream())
                .collect(Collectors.groupingBy(tag -> tag, Collectors.counting()));

        return new RatingStatistics(
                avgOverall,
                avgCleanliness,
                avgDriving,
                avgPunctuality,
                avgCommunication,
                (long) ratings.size(),
                ratingDistribution,
                tagFrequency
        );
    }

    private void validateRating(Integer rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
    }

    private double calculateWeightedAverage(List<Rating> ratings) {
        // More recent ratings get slightly higher weight
        // This is a simple time-based weighted average
        double totalWeight = 0.0;
        double weightedSum = 0.0;

        // Sort by creation date descending (newest first)
        List<Rating> sortedRatings = ratings.stream()
                .sorted(Comparator.comparing(Rating::getCreatedAt).reversed())
                .collect(Collectors.toList());

        for (int i = 0; i < sortedRatings.size(); i++) {
            // Weight decreases slightly with age (newer ratings have weight closer to 1.0)
            // Weight formula: 1.0 for newest, decreasing by 0.01 per position, minimum 0.5
            double weight = Math.max(0.5, 1.0 - (i * 0.01));
            weightedSum += sortedRatings.get(i).getOverallRating() * weight;
            totalWeight += weight;
        }

        return Math.round((weightedSum / totalWeight) * 100.0) / 100.0;
    }

    private void publishRatingUpdateEvent(Long userId, Rating.UserType userType, Double averageRating, Long totalRatings) {
        try {
            RatingUpdateEvent event = new RatingUpdateEvent(
                    userId,
                    userType,
                    averageRating,
                    totalRatings,
                    "RATING_UPDATED"
            );

            kafkaTemplate.send(RATING_UPDATE_TOPIC, userId.toString(), event);
            log.info("Published rating update event for user: {}", userId);
        } catch (Exception e) {
            log.error("Failed to publish rating update event for user: {}", userId, e);
        }
    }
}
