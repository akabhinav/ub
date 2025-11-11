package com.uber.location.controller;

import com.uber.location.dto.LocationResponse;
import com.uber.location.dto.LocationUpdateRequest;
import com.uber.location.service.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.stereotype.Controller;

import java.util.Optional;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketLocationController {

    private final LocationService locationService;

    /**
     * Handle location updates via WebSocket
     * Clients send to: /app/location/update
     */
    @MessageMapping("/location/update")
    @SendTo("/topic/location/updates")
    public LocationResponse handleLocationUpdate(@Payload LocationUpdateRequest request) {
        log.debug("Received WebSocket location update for user: {}", request.getUserId());
        return locationService.updateLocation(request);
    }

    /**
     * Subscribe to user-specific location updates
     * Clients subscribe to: /topic/location/{userId}
     */
    @SubscribeMapping("/location/{userId}")
    public LocationResponse subscribeToUserLocation(@DestinationVariable String userId) {
        log.debug("Client subscribed to location updates for user: {}", userId);

        // Send current location immediately upon subscription
        Optional<LocationResponse> currentLocation = locationService.getDriverLocation(userId);
        return currentLocation.orElse(null);
    }

    /**
     * Subscribe to ride-specific location updates
     * Clients subscribe to: /topic/ride/{rideId}
     */
    @SubscribeMapping("/ride/{rideId}")
    public void subscribeToRideLocation(@DestinationVariable String rideId) {
        log.debug("Client subscribed to location updates for ride: {}", rideId);
        // Initial ride tracking data can be sent here if needed
    }

    /**
     * Subscribe to nearby drivers updates
     * Clients subscribe to: /topic/drivers/nearby
     */
    @SubscribeMapping("/drivers/nearby")
    public void subscribeToNearbyDrivers() {
        log.debug("Client subscribed to nearby drivers updates");
        // Initial nearby drivers data can be sent here if needed
    }
}
