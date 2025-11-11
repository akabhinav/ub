package com.uber.notification.dto;

import com.uber.notification.model.Notification;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private String id;
    private String userId;
    private Notification.RecipientType recipientType;
    private Notification.NotificationType type;
    private String title;
    private String message;
    private Map<String, Object> data;
    private boolean read;
    private LocalDateTime readAt;
    private LocalDateTime sentAt;
    private Notification.DeliveryStatus deliveryStatus;
    private Set<Notification.NotificationChannel> channels;
    private LocalDateTime createdAt;

    public static NotificationResponse fromNotification(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .userId(notification.getUserId())
                .recipientType(notification.getRecipientType())
                .type(notification.getType())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .data(notification.getData())
                .read(notification.isRead())
                .readAt(notification.getReadAt())
                .sentAt(notification.getSentAt())
                .deliveryStatus(notification.getDeliveryStatus())
                .channels(notification.getChannels())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
