package com.uber.rating.dto;

import com.uber.rating.entity.Rating;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RatingUpdateEvent {

    private Long userId;
    private Rating.UserType userType;
    private Double averageRating;
    private Long totalRatings;
    private String eventType; // RATING_SUBMITTED, RATING_UPDATED
}
