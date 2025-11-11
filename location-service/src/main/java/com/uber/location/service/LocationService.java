package com.uber.location.service;

import com.uber.location.dto.LocationHistoryResponse;
import com.uber.location.dto.LocationResponse;
import com.uber.location.dto.LocationUpdateRequest;
import com.uber.location.dto.NearbyDriversResponse;
import com.uber.location.model.LocationUpdate;
import com.uber.location.model.UserType;
import com.uber.location.repository.CustomLocationRepository;
import com.uber.location.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationService {

    private final LocationRepository locationRepository;
    private final CustomLocationRepository customLocationRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final SimpMessagingTemplate messagingTemplate;
    private final CacheService cacheService;

    private static final String LOCATION_UPDATE_TOPIC = "location-updates";
    private static final int DEFAULT_HISTORY_LIMIT = 100;
    private static final int DEFAULT_NEARBY_LIMIT = 50;
    private static final double DEFAULT_SEARCH_RADIUS_METERS = 5000.0; // 5 km

    /**
     * Update user location - save to MongoDB, publish to Kafka, broadcast via WebSocket, cache in Redis
     */
    @Transactional
    public LocationResponse updateLocation(LocationUpdateRequest request) {
        log.debug("Updating location for user: {}, type: {}", request.getUserId(), request.getUserType());

        // Create LocationUpdate entity
        LocationUpdate locationUpdate = LocationUpdate.builder()
                .userId(request.getUserId())
                .userType(request.getUserType())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .location(new LocationUpdate.GeoJsonPoint(request.getLongitude(), request.getLatitude()))
                .speed(request.getSpeed())
                .heading(request.getHeading())
                .accuracy(request.getAccuracy())
                .timestamp(LocalDateTime.now())
                .rideId(request.getRideId())
                .isOnline(request.getIsOnline() != null ? request.getIsOnline() : true)
                .expiresAt(LocalDateTime.now().plusDays(7)) // TTL: 7 days
                .build();

        // Save to MongoDB
        LocationUpdate savedLocation = locationRepository.save(locationUpdate);
        log.info("Location saved for user: {}, coordinates: [{}, {}]",
                request.getUserId(), request.getLatitude(), request.getLongitude());

        // Cache latest location in Redis for quick access
        cacheService.cacheUserLocation(request.getUserId(), savedLocation);

        // Publish to Kafka for real-time processing
        publishLocationUpdate(savedLocation);

        // Broadcast via WebSocket for real-time UI updates
        broadcastLocationUpdate(savedLocation);

        return mapToLocationResponse(savedLocation);
    }

    /**
     * Get location history for a user within a time range
     */
    public LocationHistoryResponse getLocationHistory(
            String userId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Integer limit
    ) {
        log.debug("Fetching location history for user: {} from {} to {}", userId, startTime, endTime);

        int pageSize = limit != null ? limit : DEFAULT_HISTORY_LIMIT;

        List<LocationUpdate> locations = locationRepository.findByUserIdAndTimestampBetweenOrderByTimestampDesc(
                userId,
                startTime,
                endTime,
                PageRequest.of(0, pageSize)
        );

        UserType userType = locations.isEmpty() ? null : locations.get(0).getUserType();

        List<LocationHistoryResponse.LocationPoint> points = locations.stream()
                .map(this::mapToLocationPoint)
                .collect(Collectors.toList());

        return LocationHistoryResponse.builder()
                .userId(userId)
                .userType(userType)
                .locations(points)
                .totalPoints(points.size())
                .startTime(startTime)
                .endTime(endTime)
                .build();
    }

    /**
     * Get nearby drivers using MongoDB geospatial queries ($geoNear)
     */
    public NearbyDriversResponse getNearbyDrivers(
            Double latitude,
            Double longitude,
            Double radiusMeters,
            Integer limit
    ) {
        log.debug("Finding nearby drivers at [{}, {}] within {} meters",
                latitude, longitude, radiusMeters);

        double searchRadius = radiusMeters != null ? radiusMeters : DEFAULT_SEARCH_RADIUS_METERS;
        int searchLimit = limit != null ? limit : DEFAULT_NEARBY_LIMIT;

        // Use custom repository with aggregation pipeline for better performance
        List<LocationUpdate> nearbyLocations = customLocationRepository.findNearbyDriversWithDistance(
                longitude,
                latitude,
                searchRadius,
                searchLimit
        );

        List<NearbyDriversResponse.NearbyDriver> drivers = nearbyLocations.stream()
                .map(this::mapToNearbyDriver)
                .collect(Collectors.toList());

        return NearbyDriversResponse.builder()
                .drivers(drivers)
                .totalDrivers(drivers.size())
                .searchRadius(searchRadius)
                .searchCenter(NearbyDriversResponse.LocationCoordinate.builder()
                        .latitude(latitude)
                        .longitude(longitude)
                        .build())
                .build();
    }

    /**
     * Track ride - get all location updates for a specific ride
     */
    public LocationHistoryResponse trackRide(String rideId) {
        log.debug("Tracking ride: {}", rideId);

        List<LocationUpdate> rideLocations = locationRepository.findByRideIdOrderByTimestampAsc(rideId);

        if (rideLocations.isEmpty()) {
            log.warn("No location updates found for ride: {}", rideId);
            return LocationHistoryResponse.builder()
                    .locations(List.of())
                    .totalPoints(0)
                    .build();
        }

        LocationUpdate firstLocation = rideLocations.get(0);
        LocationUpdate lastLocation = rideLocations.get(rideLocations.size() - 1);

        List<LocationHistoryResponse.LocationPoint> points = rideLocations.stream()
                .map(this::mapToLocationPoint)
                .collect(Collectors.toList());

        return LocationHistoryResponse.builder()
                .userId(firstLocation.getUserId())
                .userType(firstLocation.getUserType())
                .locations(points)
                .totalPoints(points.size())
                .startTime(firstLocation.getTimestamp())
                .endTime(lastLocation.getTimestamp())
                .build();
    }

    /**
     * Get current driver location
     */
    public Optional<LocationResponse> getDriverLocation(String driverId) {
        log.debug("Fetching current location for driver: {}", driverId);

        // Try cache first
        Optional<LocationUpdate> cachedLocation = cacheService.getUserLocation(driverId);
        if (cachedLocation.isPresent()) {
            return Optional.of(mapToLocationResponse(cachedLocation.get()));
        }

        // Fallback to database
        return locationRepository.findFirstByUserIdOrderByTimestampDesc(driverId)
                .map(this::mapToLocationResponse);
    }

    /**
     * Get current rider location
     */
    public Optional<LocationResponse> getRiderLocation(String riderId) {
        log.debug("Fetching current location for rider: {}", riderId);

        // Try cache first
        Optional<LocationUpdate> cachedLocation = cacheService.getUserLocation(riderId);
        if (cachedLocation.isPresent()) {
            return Optional.of(mapToLocationResponse(cachedLocation.get()));
        }

        // Fallback to database
        return locationRepository.findFirstByUserIdOrderByTimestampDesc(riderId)
                .map(this::mapToLocationResponse);
    }

    /**
     * Get locations for multiple users efficiently
     */
    public List<LocationResponse> getLocationsForUsers(List<String> userIds) {
        log.debug("Fetching locations for {} users", userIds.size());

        List<LocationUpdate> locations = customLocationRepository.findLatestLocationsByUserIds(userIds);

        return locations.stream()
                .map(this::mapToLocationResponse)
                .collect(Collectors.toList());
    }

    /**
     * Publish location update to Kafka for downstream processing
     */
    private void publishLocationUpdate(LocationUpdate locationUpdate) {
        try {
            kafkaTemplate.send(LOCATION_UPDATE_TOPIC, locationUpdate.getUserId(), locationUpdate)
                    .addCallback(
                            result -> log.debug("Published location update to Kafka for user: {}",
                                    locationUpdate.getUserId()),
                            ex -> log.error("Failed to publish location update to Kafka for user: {}",
                                    locationUpdate.getUserId(), ex)
                    );
        } catch (Exception e) {
            log.error("Error publishing location update to Kafka", e);
            // Don't throw exception - location is already saved to MongoDB
        }
    }

    /**
     * Broadcast location update via WebSocket for real-time UI updates
     */
    private void broadcastLocationUpdate(LocationUpdate locationUpdate) {
        try {
            LocationResponse response = mapToLocationResponse(locationUpdate);

            // Broadcast to specific user channel
            messagingTemplate.convertAndSend(
                    "/topic/location/" + locationUpdate.getUserId(),
                    response
            );

            // If in a ride, broadcast to ride channel
            if (locationUpdate.getRideId() != null) {
                messagingTemplate.convertAndSend(
                        "/topic/ride/" + locationUpdate.getRideId(),
                        response
                );
            }

            // If driver and online, broadcast to nearby drivers channel for ride matching
            if (locationUpdate.getUserType() == UserType.DRIVER && Boolean.TRUE.equals(locationUpdate.getIsOnline())) {
                messagingTemplate.convertAndSend("/topic/drivers/nearby", response);
            }

            log.debug("Broadcasted location update via WebSocket for user: {}", locationUpdate.getUserId());
        } catch (Exception e) {
            log.error("Error broadcasting location update via WebSocket", e);
            // Don't throw exception - location is already saved
        }
    }

    /**
     * Map LocationUpdate to LocationResponse
     */
    private LocationResponse mapToLocationResponse(LocationUpdate locationUpdate) {
        return LocationResponse.builder()
                .id(locationUpdate.getId())
                .userId(locationUpdate.getUserId())
                .userType(locationUpdate.getUserType())
                .latitude(locationUpdate.getLatitude())
                .longitude(locationUpdate.getLongitude())
                .speed(locationUpdate.getSpeed())
                .heading(locationUpdate.getHeading())
                .accuracy(locationUpdate.getAccuracy())
                .timestamp(locationUpdate.getTimestamp())
                .rideId(locationUpdate.getRideId())
                .isOnline(locationUpdate.getIsOnline())
                .build();
    }

    /**
     * Map LocationUpdate to LocationPoint
     */
    private LocationHistoryResponse.LocationPoint mapToLocationPoint(LocationUpdate locationUpdate) {
        return LocationHistoryResponse.LocationPoint.builder()
                .id(locationUpdate.getId())
                .latitude(locationUpdate.getLatitude())
                .longitude(locationUpdate.getLongitude())
                .speed(locationUpdate.getSpeed())
                .heading(locationUpdate.getHeading())
                .accuracy(locationUpdate.getAccuracy())
                .timestamp(locationUpdate.getTimestamp())
                .rideId(locationUpdate.getRideId())
                .build();
    }

    /**
     * Map LocationUpdate to NearbyDriver
     */
    private NearbyDriversResponse.NearbyDriver mapToNearbyDriver(LocationUpdate locationUpdate) {
        return NearbyDriversResponse.NearbyDriver.builder()
                .driverId(locationUpdate.getUserId())
                .latitude(locationUpdate.getLatitude())
                .longitude(locationUpdate.getLongitude())
                .distance(null) // Will be calculated by MongoDB $geoNear
                .speed(locationUpdate.getSpeed())
                .heading(locationUpdate.getHeading())
                .lastUpdate(locationUpdate.getTimestamp())
                .isOnline(locationUpdate.getIsOnline())
                .build();
    }
}
