package com.uber.rating.dto;

import com.uber.rating.entity.AggregatedRating;
import com.uber.rating.entity.Rating;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AggregatedRatingDTO implements Serializable {

    private Long id;
    private Long userId;
    private Rating.UserType userType;
    private Double averageRating;
    private Long totalRatings;
    private Long fiveStarCount;
    private Long fourStarCount;
    private Long threeStarCount;
    private Long twoStarCount;
    private Long oneStarCount;
    private LocalDateTime lastCalculatedAt;

    public static AggregatedRatingDTO fromEntity(AggregatedRating aggregatedRating) {
        AggregatedRatingDTO dto = new AggregatedRatingDTO();
        dto.setId(aggregatedRating.getId());
        dto.setUserId(aggregatedRating.getUserId());
        dto.setUserType(aggregatedRating.getUserType());
        dto.setAverageRating(aggregatedRating.getAverageRating());
        dto.setTotalRatings(aggregatedRating.getTotalRatings());
        dto.setFiveStarCount(aggregatedRating.getFiveStarCount());
        dto.setFourStarCount(aggregatedRating.getFourStarCount());
        dto.setThreeStarCount(aggregatedRating.getThreeStarCount());
        dto.setTwoStarCount(aggregatedRating.getTwoStarCount());
        dto.setOneStarCount(aggregatedRating.getOneStarCount());
        dto.setLastCalculatedAt(aggregatedRating.getLastCalculatedAt());
        return dto;
    }
}
