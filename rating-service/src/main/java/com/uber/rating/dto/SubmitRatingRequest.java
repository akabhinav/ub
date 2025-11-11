package com.uber.rating.dto;

import com.uber.rating.entity.Rating;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmitRatingRequest {

    @NotNull(message = "Trip ID is required")
    private Long tripId;

    @NotNull(message = "Rater ID is required")
    private Long raterId;

    @NotNull(message = "Rated user ID is required")
    private Long ratedUserId;

    @NotNull(message = "Rated user type is required")
    private Rating.UserType ratedUserType;

    @NotNull(message = "Overall rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer overallRating;

    @Min(value = 1, message = "Cleanliness rating must be at least 1")
    @Max(value = 5, message = "Cleanliness rating must be at most 5")
    private Integer cleanlinessRating;

    @Min(value = 1, message = "Driving rating must be at least 1")
    @Max(value = 5, message = "Driving rating must be at most 5")
    private Integer drivingRating;

    @Min(value = 1, message = "Punctuality rating must be at least 1")
    @Max(value = 5, message = "Punctuality rating must be at most 5")
    private Integer punctualityRating;

    @Min(value = 1, message = "Communication rating must be at least 1")
    @Max(value = 5, message = "Communication rating must be at most 5")
    private Integer communicationRating;

    @Size(max = 1000, message = "Comment must not exceed 1000 characters")
    private String comment;

    private List<String> tags;
}
