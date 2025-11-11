package com.uber.rating.dto;

import com.uber.rating.entity.Rating;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RatingResponse {

    private Long id;
    private Long tripId;
    private Long raterId;
    private Long ratedUserId;
    private Rating.UserType ratedUserType;
    private Integer overallRating;
    private Integer cleanlinessRating;
    private Integer drivingRating;
    private Integer punctualityRating;
    private Integer communicationRating;
    private String comment;
    private List<String> tags;
    private Integer helpful;
    private Boolean flagged;
    private String flagReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static RatingResponse fromEntity(Rating rating) {
        RatingResponse response = new RatingResponse();
        response.setId(rating.getId());
        response.setTripId(rating.getTripId());
        response.setRaterId(rating.getRaterId());
        response.setRatedUserId(rating.getRatedUserId());
        response.setRatedUserType(rating.getRatedUserType());
        response.setOverallRating(rating.getOverallRating());
        response.setCleanlinessRating(rating.getCleanlinessRating());
        response.setDrivingRating(rating.getDrivingRating());
        response.setPunctualityRating(rating.getPunctualityRating());
        response.setCommunicationRating(rating.getCommunicationRating());
        response.setComment(rating.getComment());
        response.setTags(rating.getTags());
        response.setHelpful(rating.getHelpful());
        response.setFlagged(rating.getFlagged());
        response.setFlagReason(rating.getFlagReason());
        response.setCreatedAt(rating.getCreatedAt());
        response.setUpdatedAt(rating.getUpdatedAt());
        return response;
    }
}
