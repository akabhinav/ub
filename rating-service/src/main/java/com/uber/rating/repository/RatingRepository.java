package com.uber.rating.repository;

import com.uber.rating.entity.Rating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    Optional<Rating> findByTripId(Long tripId);

    Page<Rating> findByRatedUserId(Long ratedUserId, Pageable pageable);

    Page<Rating> findByRatedUserIdAndRatedUserType(Long ratedUserId, Rating.UserType userType, Pageable pageable);

    List<Rating> findByRatedUserIdAndRatedUserType(Long ratedUserId, Rating.UserType userType);

    @Query("SELECT AVG(r.overallRating) FROM Rating r WHERE r.ratedUserId = :userId AND r.ratedUserType = :userType")
    Double calculateAverageRating(@Param("userId") Long userId, @Param("userType") Rating.UserType userType);

    @Query("SELECT COUNT(r) FROM Rating r WHERE r.ratedUserId = :userId AND r.ratedUserType = :userType AND r.overallRating = :rating")
    Long countByRatingValue(@Param("userId") Long userId, @Param("userType") Rating.UserType userType, @Param("rating") Integer rating);

    boolean existsByTripId(Long tripId);
}
