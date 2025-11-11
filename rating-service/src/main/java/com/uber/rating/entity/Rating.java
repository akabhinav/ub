package com.uber.rating.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ratings", indexes = {
    @Index(name = "idx_trip_id", columnList = "trip_id"),
    @Index(name = "idx_rated_user_id", columnList = "rated_user_id"),
    @Index(name = "idx_rater_id", columnList = "rater_id")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trip_id", nullable = false, unique = true)
    private Long tripId;

    @Column(name = "rater_id", nullable = false)
    private Long raterId;

    @Column(name = "rated_user_id", nullable = false)
    private Long ratedUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "rated_user_type", nullable = false)
    private UserType ratedUserType;

    @Column(name = "overall_rating", nullable = false)
    private Integer overallRating;

    @Column(name = "cleanliness_rating")
    private Integer cleanlinessRating;

    @Column(name = "driving_rating")
    private Integer drivingRating;

    @Column(name = "punctuality_rating")
    private Integer punctualityRating;

    @Column(name = "communication_rating")
    private Integer communicationRating;

    @Column(name = "comment", length = 1000)
    private String comment;

    @ElementCollection
    @CollectionTable(name = "rating_tags", joinColumns = @JoinColumn(name = "rating_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    @Column(name = "helpful", nullable = false)
    private Integer helpful = 0;

    @Column(name = "flagged", nullable = false)
    private Boolean flagged = false;

    @Column(name = "flag_reason", length = 500)
    private String flagReason;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum UserType {
        DRIVER, RIDER
    }
}
