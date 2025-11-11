package com.uber.notification.service;

import com.uber.notification.dto.SendNotificationRequest;
import com.uber.notification.model.Notification;
import com.uber.notification.model.NotificationPreference;
import com.uber.notification.repository.NotificationPreferenceRepository;
import com.uber.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final PushNotificationService pushNotificationService;
    private final EmailService emailService;
    private final SMSService smsService;
    private final WebSocketNotificationService webSocketNotificationService;

    /**
     * Send notification through specified channels
     */
    @Transactional
    public Notification sendNotification(SendNotificationRequest request) {
        log.info("Sending notification to user: {} with type: {}", request.getUserId(), request.getType());

        // Create notification entity
        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .recipientType(request.getRecipientType())
                .type(request.getType())
                .title(request.getTitle())
                .message(request.getMessage())
                .data(request.getData())
                .channels(request.getChannels())
                .deliveryStatus(Notification.DeliveryStatus.PENDING)
                .sentAt(LocalDateTime.now())
                .build();

        // Save notification first
        notification = notificationRepository.save(notification);

        // Get user preferences
        NotificationPreference preference = preferenceRepository.findByUserId(request.getUserId())
                .orElse(createDefaultPreference(request.getUserId()));

        // Send through enabled channels
        sendThroughChannels(notification, preference, request.getChannels());

        // Update delivery status
        notification.setDeliveryStatus(Notification.DeliveryStatus.SENT);
        notification = notificationRepository.save(notification);

        log.info("Notification sent successfully: {}", notification.getId());
        return notification;
    }

    /**
     * Send notification to a specific user
     */
    public Notification sendToUser(String userId, Notification.RecipientType recipientType,
                                     Notification.NotificationType type, String title,
                                     String message, java.util.Map<String, Object> data,
                                     Set<Notification.NotificationChannel> channels) {

        SendNotificationRequest request = SendNotificationRequest.builder()
                .userId(userId)
                .recipientType(recipientType)
                .type(type)
                .title(title)
                .message(message)
                .data(data)
                .channels(channels)
                .build();

        return sendNotification(request);
    }

    /**
     * Send notification to a driver
     */
    public Notification sendToDriver(String driverId, Notification.NotificationType type,
                                      String title, String message,
                                      java.util.Map<String, Object> data) {

        Set<Notification.NotificationChannel> channels = Set.of(
                Notification.NotificationChannel.PUSH,
                Notification.NotificationChannel.IN_APP
        );

        return sendToUser(driverId, Notification.RecipientType.DRIVER, type, title, message, data, channels);
    }

    /**
     * Send notification to a rider
     */
    public Notification sendToRider(String riderId, Notification.NotificationType type,
                                     String title, String message,
                                     java.util.Map<String, Object> data) {

        Set<Notification.NotificationChannel> channels = Set.of(
                Notification.NotificationChannel.PUSH,
                Notification.NotificationChannel.IN_APP
        );

        return sendToUser(riderId, Notification.RecipientType.RIDER, type, title, message, data, channels);
    }

    /**
     * Mark notification as read
     */
    @Transactional
    public Notification markAsRead(String notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationId));

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
            notification.setDeliveryStatus(Notification.DeliveryStatus.READ);
            notification = notificationRepository.save(notification);

            // Send WebSocket update
            webSocketNotificationService.sendUpdate(notification.getUserId(), notificationId, "READ");
            log.info("Notification marked as read: {}", notificationId);
        }

        return notification;
    }

    /**
     * Mark all notifications as read for a user
     */
    @Transactional
    public void markAllAsRead(String userId) {
        List<Notification> unreadNotifications = notificationRepository
                .findByUserIdAndReadFalseOrderByCreatedAtDesc(userId);

        LocalDateTime now = LocalDateTime.now();
        unreadNotifications.forEach(notification -> {
            notification.setRead(true);
            notification.setReadAt(now);
            notification.setDeliveryStatus(Notification.DeliveryStatus.READ);
        });

        notificationRepository.saveAll(unreadNotifications);
        log.info("Marked {} notifications as read for user: {}", unreadNotifications.size(), userId);
    }

    /**
     * Get notifications for a user (paginated)
     */
    public Page<Notification> getNotifications(String userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    /**
     * Get unread notifications for a user
     */
    public List<Notification> getUnreadNotifications(String userId) {
        return notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId);
    }

    /**
     * Get unread notification count
     */
    public long getUnreadCount(String userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    /**
     * Delete notification
     */
    @Transactional
    public void deleteNotification(String notificationId) {
        notificationRepository.deleteById(notificationId);
        log.info("Notification deleted: {}", notificationId);
    }

    /**
     * Delete old notifications (cleanup job)
     */
    @Transactional
    public void deleteOldNotifications(String userId, int daysOld) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysOld);
        notificationRepository.deleteByUserIdAndCreatedAtBefore(userId, cutoffDate);
        log.info("Deleted notifications older than {} days for user: {}", daysOld, userId);
    }

    /**
     * Send notification through multiple channels based on preferences
     */
    private void sendThroughChannels(Notification notification, NotificationPreference preference,
                                     Set<Notification.NotificationChannel> requestedChannels) {

        // Always send through IN_APP channel (WebSocket)
        if (requestedChannels.contains(Notification.NotificationChannel.IN_APP) && preference.isInAppEnabled()) {
            webSocketNotificationService.sendToUser(notification.getUserId(), notification);
        }

        // Send PUSH notification
        if (requestedChannels.contains(Notification.NotificationChannel.PUSH) && preference.isPushEnabled()) {
            if (preference.getFcmToken() != null && !preference.getFcmToken().isEmpty()) {
                pushNotificationService.sendPushNotification(preference.getFcmToken(), notification);
            } else {
                log.warn("FCM token not found for user: {}", notification.getUserId());
            }
        }

        // Send EMAIL notification
        if (requestedChannels.contains(Notification.NotificationChannel.EMAIL) && preference.isEmailEnabled()) {
            // In production, fetch user email from User service
            String userEmail = notification.getUserId() + "@uber.com"; // Placeholder
            emailService.sendEmail(userEmail, notification);
        }

        // Send SMS notification
        if (requestedChannels.contains(Notification.NotificationChannel.SMS) && preference.isSmsEnabled()) {
            // In production, fetch user phone from User service
            String phoneNumber = "+1234567890"; // Placeholder
            smsService.sendSMS(phoneNumber, notification);
        }
    }

    /**
     * Create default notification preference for new user
     */
    private NotificationPreference createDefaultPreference(String userId) {
        NotificationPreference preference = NotificationPreference.builder()
                .userId(userId)
                .emailEnabled(true)
                .smsEnabled(true)
                .pushEnabled(true)
                .inAppEnabled(true)
                .preferredLanguage("en")
                .build();

        return preferenceRepository.save(preference);
    }

    /**
     * Update notification preference
     */
    @Transactional
    public NotificationPreference updatePreference(NotificationPreference preference) {
        return preferenceRepository.save(preference);
    }

    /**
     * Get notification preference
     */
    public NotificationPreference getPreference(String userId) {
        return preferenceRepository.findByUserId(userId)
                .orElse(createDefaultPreference(userId));
    }
}
