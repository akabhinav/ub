package com.uber.rating.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RatingStatistics {

    private Double averageOverallRating;
    private Double averageCleanlinessRating;
    private Double averageDrivingRating;
    private Double averagePunctualityRating;
    private Double averageCommunicationRating;
    private Long totalRatings;
    private Map<Integer, Long> ratingDistribution; // Star count -> count
    private Map<String, Long> tagFrequency; // Tag -> count
}
