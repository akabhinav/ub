package com.uber.notification.controller;

import com.uber.common.dto.ApiResponse;
import com.uber.notification.dto.NotificationPreferenceDTO;
import com.uber.notification.dto.NotificationResponse;
import com.uber.notification.dto.SendNotificationRequest;
import com.uber.notification.model.Notification;
import com.uber.notification.model.NotificationPreference;
import com.uber.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Send a notification
     */
    @PostMapping("/send")
    public ResponseEntity<ApiResponse<NotificationResponse>> sendNotification(
            @Valid @RequestBody SendNotificationRequest request) {

        log.info("Received request to send notification to user: {}", request.getUserId());

        try {
            Notification notification = notificationService.sendNotification(request);
            NotificationResponse response = NotificationResponse.fromNotification(notification);

            return ResponseEntity.ok(ApiResponse.success(response, "Notification sent successfully"));

        } catch (Exception e) {
            log.error("Failed to send notification", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to send notification: " + e.getMessage()));
        }
    }

    /**
     * Get notifications for a user (paginated)
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getUserNotifications(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.info("Fetching notifications for user: {}", userId);

        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Notification> notifications = notificationService.getNotifications(userId, pageable);

            Page<NotificationResponse> response = notifications.map(NotificationResponse::fromNotification);

            return ResponseEntity.ok(ApiResponse.success(response, "Notifications retrieved successfully"));

        } catch (Exception e) {
            log.error("Failed to fetch notifications for user: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch notifications: " + e.getMessage()));
        }
    }

    /**
     * Get unread notifications for a user
     */
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getUnreadNotifications(
            @PathVariable String userId) {

        log.info("Fetching unread notifications for user: {}", userId);

        try {
            List<Notification> notifications = notificationService.getUnreadNotifications(userId);
            List<NotificationResponse> response = notifications.stream()
                    .map(NotificationResponse::fromNotification)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(response, "Unread notifications retrieved successfully"));

        } catch (Exception e) {
            log.error("Failed to fetch unread notifications for user: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch unread notifications: " + e.getMessage()));
        }
    }

    /**
     * Get unread notification count
     */
    @GetMapping("/user/{userId}/unread/count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount(@PathVariable String userId) {

        log.info("Fetching unread count for user: {}", userId);

        try {
            long count = notificationService.getUnreadCount(userId);
            Map<String, Long> response = new HashMap<>();
            response.put("unreadCount", count);

            return ResponseEntity.ok(ApiResponse.success(response, "Unread count retrieved successfully"));

        } catch (Exception e) {
            log.error("Failed to fetch unread count for user: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch unread count: " + e.getMessage()));
        }
    }

    /**
     * Mark notification as read
     */
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(@PathVariable String notificationId) {

        log.info("Marking notification as read: {}", notificationId);

        try {
            Notification notification = notificationService.markAsRead(notificationId);
            NotificationResponse response = NotificationResponse.fromNotification(notification);

            return ResponseEntity.ok(ApiResponse.success(response, "Notification marked as read"));

        } catch (RuntimeException e) {
            log.error("Notification not found: {}", notificationId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Notification not found"));

        } catch (Exception e) {
            log.error("Failed to mark notification as read: {}", notificationId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to mark notification as read: " + e.getMessage()));
        }
    }

    /**
     * Mark all notifications as read
     */
    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(@PathVariable String userId) {

        log.info("Marking all notifications as read for user: {}", userId);

        try {
            notificationService.markAllAsRead(userId);
            return ResponseEntity.ok(ApiResponse.success(null, "All notifications marked as read"));

        } catch (Exception e) {
            log.error("Failed to mark all notifications as read for user: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to mark all notifications as read: " + e.getMessage()));
        }
    }

    /**
     * Delete a notification
     */
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(@PathVariable String notificationId) {

        log.info("Deleting notification: {}", notificationId);

        try {
            notificationService.deleteNotification(notificationId);
            return ResponseEntity.ok(ApiResponse.success(null, "Notification deleted successfully"));

        } catch (Exception e) {
            log.error("Failed to delete notification: {}", notificationId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to delete notification: " + e.getMessage()));
        }
    }

    /**
     * Get notification preferences for a user
     */
    @GetMapping("/preferences/{userId}")
    public ResponseEntity<ApiResponse<NotificationPreferenceDTO>> getPreferences(@PathVariable String userId) {

        log.info("Fetching notification preferences for user: {}", userId);

        try {
            NotificationPreference preference = notificationService.getPreference(userId);
            NotificationPreferenceDTO response = NotificationPreferenceDTO.fromNotificationPreference(preference);

            return ResponseEntity.ok(ApiResponse.success(response, "Preferences retrieved successfully"));

        } catch (Exception e) {
            log.error("Failed to fetch preferences for user: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch preferences: " + e.getMessage()));
        }
    }

    /**
     * Update notification preferences
     */
    @PostMapping("/preferences")
    public ResponseEntity<ApiResponse<NotificationPreferenceDTO>> updatePreferences(
            @Valid @RequestBody NotificationPreferenceDTO preferenceDTO) {

        log.info("Updating notification preferences for user: {}", preferenceDTO.getUserId());

        try {
            NotificationPreference preference = preferenceDTO.toNotificationPreference();
            preference = notificationService.updatePreference(preference);

            NotificationPreferenceDTO response = NotificationPreferenceDTO.fromNotificationPreference(preference);

            return ResponseEntity.ok(ApiResponse.success(response, "Preferences updated successfully"));

        } catch (Exception e) {
            log.error("Failed to update preferences", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to update preferences: " + e.getMessage()));
        }
    }

    /**
     * WebSocket endpoint - Subscribe to user notifications
     * Clients connect to: /app/subscribe/{userId}
     * Notifications sent to: /topic/notifications/{userId}
     */
    @MessageMapping("/subscribe/{userId}")
    @SendTo("/topic/notifications/{userId}")
    public NotificationResponse subscribeToNotifications(@DestinationVariable String userId) {
        log.info("User subscribed to notifications: {}", userId);
        // Return acknowledgment
        return NotificationResponse.builder()
                .message("Successfully subscribed to notifications")
                .build();
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "notification-service");
        return ResponseEntity.ok(response);
    }
}
