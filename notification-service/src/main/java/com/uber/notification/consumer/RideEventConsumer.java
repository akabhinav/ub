package com.uber.notification.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uber.notification.model.Notification;
import com.uber.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class RideEventConsumer {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    /**
     * Listen for ride created events
     */
    @KafkaListener(topics = "ride-created", groupId = "notification-service")
    public void consumeRideCreated(String message) {
        try {
            log.info("Received ride-created event: {}", message);
            JsonNode event = objectMapper.readTree(message);

            String riderId = event.get("riderId").asText();
            String rideId = event.get("rideId").asText();

            Map<String, Object> data = new HashMap<>();
            data.put("rideId", rideId);

            notificationService.sendToRider(
                    riderId,
                    Notification.NotificationType.SYSTEM_ALERT,
                    "Ride Requested",
                    "Your ride request has been received. Searching for nearby drivers...",
                    data
            );

            log.info("Sent ride created notification to rider: {}", riderId);

        } catch (Exception e) {
            log.error("Error processing ride-created event", e);
        }
    }

    /**
     * Listen for ride assigned events
     */
    @KafkaListener(topics = "ride-assigned", groupId = "notification-service")
    public void consumeRideAssigned(String message) {
        try {
            log.info("Received ride-assigned event: {}", message);
            JsonNode event = objectMapper.readTree(message);

            String riderId = event.get("riderId").asText();
            String driverId = event.get("driverId").asText();
            String rideId = event.get("rideId").asText();
            String driverName = event.has("driverName") ? event.get("driverName").asText() : "Your driver";

            Map<String, Object> data = new HashMap<>();
            data.put("rideId", rideId);
            data.put("driverId", driverId);
            data.put("driverName", driverName);

            // Notify rider
            notificationService.sendToRider(
                    riderId,
                    Notification.NotificationType.RIDE_ASSIGNED,
                    "Driver Assigned",
                    driverName + " is on the way to pick you up!",
                    data
            );

            // Notify driver
            notificationService.sendToDriver(
                    driverId,
                    Notification.NotificationType.RIDE_ASSIGNED,
                    "New Ride Assigned",
                    "You have a new ride request. Please proceed to pickup location.",
                    data
            );

            log.info("Sent ride assigned notifications to rider: {} and driver: {}", riderId, driverId);

        } catch (Exception e) {
            log.error("Error processing ride-assigned event", e);
        }
    }

    /**
     * Listen for driver arrived events
     */
    @KafkaListener(topics = "driver-arrived", groupId = "notification-service")
    public void consumeDriverArrived(String message) {
        try {
            log.info("Received driver-arrived event: {}", message);
            JsonNode event = objectMapper.readTree(message);

            String riderId = event.get("riderId").asText();
            String driverId = event.get("driverId").asText();
            String rideId = event.get("rideId").asText();

            Map<String, Object> data = new HashMap<>();
            data.put("rideId", rideId);
            data.put("driverId", driverId);

            notificationService.sendToRider(
                    riderId,
                    Notification.NotificationType.DRIVER_ARRIVED,
                    "Driver Arrived",
                    "Your driver has arrived at the pickup location!",
                    data
            );

            log.info("Sent driver arrived notification to rider: {}", riderId);

        } catch (Exception e) {
            log.error("Error processing driver-arrived event", e);
        }
    }

    /**
     * Listen for trip started events
     */
    @KafkaListener(topics = "trip-started", groupId = "notification-service")
    public void consumeTripStarted(String message) {
        try {
            log.info("Received trip-started event: {}", message);
            JsonNode event = objectMapper.readTree(message);

            String riderId = event.get("riderId").asText();
            String driverId = event.get("driverId").asText();
            String rideId = event.get("rideId").asText();

            Map<String, Object> data = new HashMap<>();
            data.put("rideId", rideId);

            notificationService.sendToRider(
                    riderId,
                    Notification.NotificationType.TRIP_STARTED,
                    "Trip Started",
                    "Your trip has started. Enjoy your ride!",
                    data
            );

            notificationService.sendToDriver(
                    driverId,
                    Notification.NotificationType.TRIP_STARTED,
                    "Trip Started",
                    "Trip has started. Drive safely!",
                    data
            );

            log.info("Sent trip started notifications to rider: {} and driver: {}", riderId, driverId);

        } catch (Exception e) {
            log.error("Error processing trip-started event", e);
        }
    }

    /**
     * Listen for trip completed events
     */
    @KafkaListener(topics = "trip-completed", groupId = "notification-service")
    public void consumeTripCompleted(String message) {
        try {
            log.info("Received trip-completed event: {}", message);
            JsonNode event = objectMapper.readTree(message);

            String riderId = event.get("riderId").asText();
            String driverId = event.get("driverId").asText();
            String rideId = event.get("rideId").asText();
            double fare = event.has("fare") ? event.get("fare").asDouble() : 0.0;

            Map<String, Object> data = new HashMap<>();
            data.put("rideId", rideId);
            data.put("fare", fare);

            notificationService.sendToRider(
                    riderId,
                    Notification.NotificationType.TRIP_COMPLETED,
                    "Trip Completed",
                    String.format("Your trip is complete. Total fare: $%.2f. Please rate your driver.", fare),
                    data
            );

            notificationService.sendToDriver(
                    driverId,
                    Notification.NotificationType.TRIP_COMPLETED,
                    "Trip Completed",
                    "Trip completed successfully. Please rate your rider.",
                    data
            );

            log.info("Sent trip completed notifications to rider: {} and driver: {}", riderId, driverId);

        } catch (Exception e) {
            log.error("Error processing trip-completed event", e);
        }
    }

    /**
     * Listen for payment success events
     */
    @KafkaListener(topics = "payment-processed", groupId = "notification-service")
    public void consumePaymentProcessed(String message) {
        try {
            log.info("Received payment-processed event: {}", message);
            JsonNode event = objectMapper.readTree(message);

            String riderId = event.get("riderId").asText();
            String rideId = event.get("rideId").asText();
            double amount = event.has("amount") ? event.get("amount").asDouble() : 0.0;
            String status = event.has("status") ? event.get("status").asText() : "SUCCESS";

            Map<String, Object> data = new HashMap<>();
            data.put("rideId", rideId);
            data.put("amount", amount);
            data.put("status", status);

            if ("SUCCESS".equals(status)) {
                notificationService.sendToRider(
                        riderId,
                        Notification.NotificationType.PAYMENT_SUCCESS,
                        "Payment Successful",
                        String.format("Your payment of $%.2f has been processed successfully.", amount),
                        data
                );
            } else {
                notificationService.sendToRider(
                        riderId,
                        Notification.NotificationType.SYSTEM_ALERT,
                        "Payment Failed",
                        "Payment failed. Please update your payment method.",
                        data
                );
            }

            log.info("Sent payment notification to rider: {}", riderId);

        } catch (Exception e) {
            log.error("Error processing payment-processed event", e);
        }
    }

    /**
     * Listen for promo/offer events
     */
    @KafkaListener(topics = "promo-created", groupId = "notification-service")
    public void consumePromoCreated(String message) {
        try {
            log.info("Received promo-created event: {}", message);
            JsonNode event = objectMapper.readTree(message);

            String promoCode = event.get("promoCode").asText();
            String description = event.has("description") ? event.get("description").asText() : "Special offer available!";

            Map<String, Object> data = new HashMap<>();
            data.put("promoCode", promoCode);

            // In production, send to targeted users or all users based on promo type
            log.info("Promo notification ready: {}", promoCode);

        } catch (Exception e) {
            log.error("Error processing promo-created event", e);
        }
    }

    /**
     * Listen for rating events
     */
    @KafkaListener(topics = "rating-submitted", groupId = "notification-service")
    public void consumeRatingSubmitted(String message) {
        try {
            log.info("Received rating-submitted event: {}", message);
            JsonNode event = objectMapper.readTree(message);

            String ratedUserId = event.get("ratedUserId").asText();
            String raterType = event.get("raterType").asText();
            double rating = event.has("rating") ? event.get("rating").asDouble() : 0.0;

            Map<String, Object> data = new HashMap<>();
            data.put("rating", rating);

            boolean isDriver = "RIDER".equals(raterType); // If rider rated, then the rated user is driver

            notificationService.sendToUser(
                    ratedUserId,
                    isDriver ? Notification.RecipientType.DRIVER : Notification.RecipientType.RIDER,
                    isDriver ? Notification.NotificationType.DRIVER_RATING : Notification.NotificationType.RIDER_RATING,
                    "New Rating Received",
                    String.format("You received a %.1f star rating!", rating),
                    data,
                    Set.of(Notification.NotificationChannel.IN_APP)
            );

            log.info("Sent rating notification to user: {}", ratedUserId);

        } catch (Exception e) {
            log.error("Error processing rating-submitted event", e);
        }
    }
}
