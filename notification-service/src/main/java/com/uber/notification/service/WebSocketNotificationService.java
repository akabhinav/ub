package com.uber.notification.service;

import com.uber.notification.dto.NotificationResponse;
import com.uber.notification.model.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Send real-time notification to user via WebSocket
     */
    public void sendToUser(String userId, Notification notification) {
        try {
            NotificationResponse response = NotificationResponse.fromNotification(notification);
            String destination = "/topic/notifications/" + userId;

            messagingTemplate.convertAndSend(destination, response);
            log.info("Sent WebSocket notification to user: {} at destination: {}", userId, destination);

        } catch (Exception e) {
            log.error("Failed to send WebSocket notification to user: {}", userId, e);
        }
    }

    /**
     * Send notification to all connected clients
     */
    public void sendToAll(Notification notification) {
        try {
            NotificationResponse response = NotificationResponse.fromNotification(notification);
            messagingTemplate.convertAndSend("/topic/notifications/broadcast", response);
            log.info("Sent broadcast WebSocket notification");

        } catch (Exception e) {
            log.error("Failed to send broadcast WebSocket notification", e);
        }
    }

    /**
     * Send notification to specific driver
     */
    public void sendToDriver(String driverId, Notification notification) {
        try {
            NotificationResponse response = NotificationResponse.fromNotification(notification);
            String destination = "/topic/notifications/driver/" + driverId;

            messagingTemplate.convertAndSend(destination, response);
            log.info("Sent WebSocket notification to driver: {} at destination: {}", driverId, destination);

        } catch (Exception e) {
            log.error("Failed to send WebSocket notification to driver: {}", driverId, e);
        }
    }

    /**
     * Send notification to specific rider
     */
    public void sendToRider(String riderId, Notification notification) {
        try {
            NotificationResponse response = NotificationResponse.fromNotification(notification);
            String destination = "/topic/notifications/rider/" + riderId;

            messagingTemplate.convertAndSend(destination, response);
            log.info("Sent WebSocket notification to rider: {} at destination: {}", riderId, destination);

        } catch (Exception e) {
            log.error("Failed to send WebSocket notification to rider: {}", riderId, e);
        }
    }

    /**
     * Send update notification (for read status, etc.)
     */
    public void sendUpdate(String userId, String notificationId, String action) {
        try {
            String destination = "/topic/notifications/" + userId + "/updates";
            messagingTemplate.convertAndSend(destination,
                java.util.Map.of("notificationId", notificationId, "action", action));
            log.info("Sent update notification to user: {}", userId);

        } catch (Exception e) {
            log.error("Failed to send update notification to user: {}", userId, e);
        }
    }
}
