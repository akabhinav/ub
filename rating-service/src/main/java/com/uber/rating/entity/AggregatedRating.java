package com.uber.rating.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "aggregated_ratings", indexes = {
    @Index(name = "idx_user_id_type", columnList = "user_id, user_type", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AggregatedRating implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", nullable = false)
    private Rating.UserType userType;

    @Column(name = "average_rating", nullable = false)
    private Double averageRating;

    @Column(name = "total_ratings", nullable = false)
    private Long totalRatings = 0L;

    @Column(name = "five_star_count", nullable = false)
    private Long fiveStarCount = 0L;

    @Column(name = "four_star_count", nullable = false)
    private Long fourStarCount = 0L;

    @Column(name = "three_star_count", nullable = false)
    private Long threeStarCount = 0L;

    @Column(name = "two_star_count", nullable = false)
    private Long twoStarCount = 0L;

    @Column(name = "one_star_count", nullable = false)
    private Long oneStarCount = 0L;

    @Column(name = "last_calculated_at", nullable = false)
    private LocalDateTime lastCalculatedAt;
}
