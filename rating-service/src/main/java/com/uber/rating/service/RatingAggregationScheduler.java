package com.uber.rating.service;

import com.uber.rating.entity.Rating;
import com.uber.rating.repository.RatingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class RatingAggregationScheduler {

    private final RatingService ratingService;
    private final RatingRepository ratingRepository;

    /**
     * Recalculate aggregated ratings for all users every hour
     * This ensures data consistency and updates cached values
     */
    @Scheduled(cron = "0 0 * * * *") // Run every hour at minute 0
    public void recalculateAllAggregatedRatings() {
        log.info("Starting scheduled recalculation of aggregated ratings");

        try {
            // Get all unique combinations of userId and userType from ratings
            List<Rating> allRatings = ratingRepository.findAll();

            // Group by userId and userType
            Set<UserTypeKey> userKeys = allRatings.stream()
                    .map(r -> new UserTypeKey(r.getRatedUserId(), r.getRatedUserType()))
                    .collect(Collectors.toSet());

            log.info("Found {} unique user-type combinations to recalculate", userKeys.size());

            int successCount = 0;
            int errorCount = 0;

            for (UserTypeKey key : userKeys) {
                try {
                    ratingService.updateAggregatedRating(key.userId, key.userType);
                    successCount++;
                } catch (Exception e) {
                    log.error("Failed to update aggregated rating for user: {} of type: {}",
                            key.userId, key.userType, e);
                    errorCount++;
                }
            }

            log.info("Completed scheduled recalculation. Success: {}, Errors: {}", successCount, errorCount);

        } catch (Exception e) {
            log.error("Error during scheduled aggregated rating recalculation", e);
        }
    }

    /**
     * Clean up flagged ratings older than 30 days (optional maintenance task)
     * This can be adjusted based on business requirements
     */
    @Scheduled(cron = "0 0 2 * * *") // Run every day at 2 AM
    public void cleanupOldFlaggedRatings() {
        log.info("Starting cleanup of old flagged ratings");
        // This is a placeholder for future implementation
        // Could be used to review and handle flagged ratings
    }

    private static class UserTypeKey {
        Long userId;
        Rating.UserType userType;

        UserTypeKey(Long userId, Rating.UserType userType) {
            this.userId = userId;
            this.userType = userType;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            UserTypeKey that = (UserTypeKey) o;
            return userId.equals(that.userId) && userType == that.userType;
        }

        @Override
        public int hashCode() {
            return userId.hashCode() * 31 + userType.hashCode();
        }
    }
}
