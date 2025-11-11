package com.uber.location.repository;

import com.mongodb.client.model.geojson.Point;
import com.mongodb.client.model.geojson.Position;
import com.uber.location.model.LocationUpdate;
import com.uber.location.model.UserType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.GeoNearOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.NearQuery;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class CustomLocationRepositoryImpl implements CustomLocationRepository {

    private final MongoTemplate mongoTemplate;

    @Override
    public List<LocationUpdate> findNearbyDriversWithDistance(
            double longitude,
            double latitude,
            double maxDistanceMeters,
            int limit
    ) {
        // Create GeoJSON Point
        Point location = new Point(new Position(longitude, latitude));

        // Create NearQuery with distance limit
        NearQuery nearQuery = NearQuery.near(location)
                .maxDistance(maxDistanceMeters)
                .spherical(true)
                .limit(limit)
                .query(Query.query(
                        Criteria.where("userType").is(UserType.DRIVER)
                                .and("isOnline").is(true)
                ));

        // Create GeoNear aggregation operation
        GeoNearOperation geoNearOperation = Aggregation.geoNear(nearQuery, "distance");

        // Execute aggregation
        Aggregation aggregation = Aggregation.newAggregation(
                geoNearOperation,
                Aggregation.sort(Sort.by(Sort.Direction.ASC, "distance")),
                Aggregation.limit(limit)
        );

        AggregationResults<LocationUpdate> results = mongoTemplate.aggregate(
                aggregation,
                "location_updates",
                LocationUpdate.class
        );

        return results.getMappedResults();
    }

    @Override
    public List<LocationUpdate> findLatestLocationsByUserIds(List<String> userIds) {
        // Use aggregation pipeline to get the latest location for each user efficiently
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("userId").in(userIds)),
                Aggregation.sort(Sort.by(Sort.Direction.DESC, "timestamp")),
                Aggregation.group("userId")
                        .first("$$ROOT").as("latestLocation"),
                Aggregation.replaceRoot("latestLocation")
        );

        AggregationResults<LocationUpdate> results = mongoTemplate.aggregate(
                aggregation,
                "location_updates",
                LocationUpdate.class
        );

        return results.getMappedResults();
    }
}
