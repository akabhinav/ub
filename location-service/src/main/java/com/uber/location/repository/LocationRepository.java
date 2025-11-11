package com.uber.location.repository;

import com.uber.location.model.LocationUpdate;
import com.uber.location.model.UserType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LocationRepository extends MongoRepository<LocationUpdate, String> {

    /**
     * Find most recent location for a user
     */
    Optional<LocationUpdate> findFirstByUserIdOrderByTimestampDesc(String userId);

    /**
     * Find location history for a user
     */
    List<LocationUpdate> findByUserIdAndTimestampBetweenOrderByTimestampDesc(
            String userId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Pageable pageable
    );

    /**
     * Find location history for a ride
     */
    List<LocationUpdate> findByRideIdOrderByTimestampAsc(String rideId);

    /**
     * Find nearby drivers using geospatial query
     * Note: This is a basic query. For production, use custom implementation with aggregation
     */
    @Query("{ 'location': { $near: { $geometry: { type: 'Point', coordinates: [?0, ?1] }, $maxDistance: ?2 } }, 'userType': 'DRIVER', 'isOnline': true }")
    List<LocationUpdate> findNearbyDrivers(double longitude, double latitude, double maxDistanceMeters);

    /**
     * Find all online drivers
     */
    List<LocationUpdate> findByUserTypeAndIsOnlineTrueOrderByTimestampDesc(UserType userType);

    /**
     * Delete old location updates for a user (keep only recent)
     */
    void deleteByUserIdAndTimestampBefore(String userId, LocalDateTime timestamp);

    /**
     * Count location updates for a user in a time range
     */
    long countByUserIdAndTimestampBetween(String userId, LocalDateTime startTime, LocalDateTime endTime);
}
