package com.uber.notification.dto;

import com.uber.notification.model.NotificationPreference;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationPreferenceDTO {

    private String id;

    @NotBlank(message = "User ID is required")
    private String userId;

    @Builder.Default
    private boolean emailEnabled = true;

    @Builder.Default
    private boolean smsEnabled = true;

    @Builder.Default
    private boolean pushEnabled = true;

    @Builder.Default
    private boolean inAppEnabled = true;

    @Builder.Default
    private String preferredLanguage = "en";

    private String fcmToken;

    public static NotificationPreferenceDTO fromNotificationPreference(NotificationPreference preference) {
        return NotificationPreferenceDTO.builder()
                .id(preference.getId())
                .userId(preference.getUserId())
                .emailEnabled(preference.isEmailEnabled())
                .smsEnabled(preference.isSmsEnabled())
                .pushEnabled(preference.isPushEnabled())
                .inAppEnabled(preference.isInAppEnabled())
                .preferredLanguage(preference.getPreferredLanguage())
                .fcmToken(preference.getFcmToken())
                .build();
    }

    public NotificationPreference toNotificationPreference() {
        return NotificationPreference.builder()
                .id(this.id)
                .userId(this.userId)
                .emailEnabled(this.emailEnabled)
                .smsEnabled(this.smsEnabled)
                .pushEnabled(this.pushEnabled)
                .inAppEnabled(this.inAppEnabled)
                .preferredLanguage(this.preferredLanguage)
                .fcmToken(this.fcmToken)
                .build();
    }
}
