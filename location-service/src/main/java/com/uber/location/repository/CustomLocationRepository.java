package com.uber.location.repository;

import com.uber.location.model.LocationUpdate;
import java.util.List;

public interface CustomLocationRepository {

    /**
     * Find nearby drivers using MongoDB aggregation pipeline with $geoNear
     * This provides better performance and more control than basic queries
     */
    List<LocationUpdate> findNearbyDriversWithDistance(
            double longitude,
            double latitude,
            double maxDistanceMeters,
            int limit
    );

    /**
     * Get the most recent location for multiple users efficiently
     */
    List<LocationUpdate> findLatestLocationsByUserIds(List<String> userIds);
}
