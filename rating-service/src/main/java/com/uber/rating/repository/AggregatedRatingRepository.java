package com.uber.rating.repository;

import com.uber.rating.entity.AggregatedRating;
import com.uber.rating.entity.Rating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AggregatedRatingRepository extends JpaRepository<AggregatedRating, Long> {

    Optional<AggregatedRating> findByUserIdAndUserType(Long userId, Rating.UserType userType);

    @Query("SELECT ar FROM AggregatedRating ar WHERE ar.userType = :userType ORDER BY ar.averageRating DESC, ar.totalRatings DESC")
    Page<AggregatedRating> findTopRatedUsers(Rating.UserType userType, Pageable pageable);
}
