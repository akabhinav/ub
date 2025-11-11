package com.uber.notification.service;

import com.google.firebase.messaging.*;
import com.uber.notification.model.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class PushNotificationService {

    /**
     * Send push notification via Firebase Cloud Messaging
     */
    public CompletableFuture<String> sendPushNotification(String fcmToken, Notification notification) {
        if (fcmToken == null || fcmToken.isEmpty()) {
            log.warn("FCM token is null or empty for user: {}", notification.getUserId());
            return CompletableFuture.completedFuture(null);
        }

        try {
            Message message = Message.builder()
                    .setToken(fcmToken)
                    .setNotification(
                            com.google.firebase.messaging.Notification.builder()
                                    .setTitle(notification.getTitle())
                                    .setBody(notification.getMessage())
                                    .build()
                    )
                    .putAllData(convertToStringMap(notification.getData()))
                    .setAndroidConfig(AndroidConfig.builder()
                            .setPriority(AndroidConfig.Priority.HIGH)
                            .setNotification(AndroidNotification.builder()
                                    .setSound("default")
                                    .setColor("#FF6B00")
                                    .build())
                            .build())
                    .setApnsConfig(ApnsConfig.builder()
                            .setAps(Aps.builder()
                                    .setSound("default")
                                    .setBadge(1)
                                    .build())
                            .build())
                    .build();

            return CompletableFuture.supplyAsync(() -> {
                try {
                    String response = FirebaseMessaging.getInstance().send(message);
                    log.info("Successfully sent push notification to user: {} with response: {}",
                            notification.getUserId(), response);
                    return response;
                } catch (FirebaseMessagingException e) {
                    log.error("Failed to send push notification to user: {}", notification.getUserId(), e);
                    return null;
                }
            });
        } catch (Exception e) {
            log.error("Error preparing push notification for user: {}", notification.getUserId(), e);
            return CompletableFuture.completedFuture(null);
        }
    }

    /**
     * Send push notification to multiple devices
     */
    public CompletableFuture<BatchResponse> sendMulticastNotification(
            java.util.List<String> fcmTokens, Notification notification) {

        if (fcmTokens == null || fcmTokens.isEmpty()) {
            log.warn("No FCM tokens provided for multicast notification");
            return CompletableFuture.completedFuture(null);
        }

        try {
            MulticastMessage message = MulticastMessage.builder()
                    .addAllTokens(fcmTokens)
                    .setNotification(
                            com.google.firebase.messaging.Notification.builder()
                                    .setTitle(notification.getTitle())
                                    .setBody(notification.getMessage())
                                    .build()
                    )
                    .putAllData(convertToStringMap(notification.getData()))
                    .build();

            return CompletableFuture.supplyAsync(() -> {
                try {
                    BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
                    log.info("Successfully sent multicast notification. Success: {}, Failure: {}",
                            response.getSuccessCount(), response.getFailureCount());
                    return response;
                } catch (FirebaseMessagingException e) {
                    log.error("Failed to send multicast notification", e);
                    return null;
                }
            });
        } catch (Exception e) {
            log.error("Error preparing multicast notification", e);
            return CompletableFuture.completedFuture(null);
        }
    }

    /**
     * Convert Map<String, Object> to Map<String, String> for FCM data payload
     */
    private Map<String, String> convertToStringMap(Map<String, Object> data) {
        Map<String, String> stringMap = new java.util.HashMap<>();
        if (data != null) {
            data.forEach((key, value) -> {
                if (value != null) {
                    stringMap.put(key, value.toString());
                }
            });
        }
        return stringMap;
    }
}
