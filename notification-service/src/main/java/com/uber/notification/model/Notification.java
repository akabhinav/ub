package com.uber.notification.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "notifications")
public class Notification {

    @Id
    private String id;

    @Indexed
    private String userId;

    private RecipientType recipientType;

    private NotificationType type;

    private String title;

    private String message;

    @Builder.Default
    private Map<String, Object> data = new HashMap<>();

    @Builder.Default
    private boolean read = false;

    private LocalDateTime readAt;

    private LocalDateTime sentAt;

    private DeliveryStatus deliveryStatus;

    @Builder.Default
    private Set<NotificationChannel> channels = new HashSet<>();

    @CreatedDate
    private LocalDateTime createdAt;

    public enum RecipientType {
        RIDER,
        DRIVER
    }

    public enum NotificationType {
        RIDE_ASSIGNED,
        DRIVER_ARRIVED,
        TRIP_STARTED,
        TRIP_COMPLETED,
        PAYMENT_SUCCESS,
        PROMO,
        SYSTEM_ALERT,
        DRIVER_RATING,
        RIDER_RATING
    }

    public enum DeliveryStatus {
        PENDING,
        SENT,
        DELIVERED,
        FAILED,
        READ
    }

    public enum NotificationChannel {
        EMAIL,
        SMS,
        PUSH,
        IN_APP
    }
}
