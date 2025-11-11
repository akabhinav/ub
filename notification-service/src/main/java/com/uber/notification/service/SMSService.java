package com.uber.notification.service;

import com.uber.notification.model.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class SMSService {

    /**
     * Send SMS notification (simulated)
     * In production, integrate with services like Twilio, AWS SNS, or Nexmo
     */
    @Async
    public CompletableFuture<Boolean> sendSMS(String phoneNumber, Notification notification) {
        try {
            log.info("Simulating SMS send to: {}", phoneNumber);
            log.info("SMS Message: {}", formatSmsMessage(notification));

            // Simulate SMS sending delay
            Thread.sleep(300);

            // In production, use actual SMS service:
            // Example with Twilio:
            // Message message = Message.creator(
            //     new PhoneNumber(phoneNumber),
            //     new PhoneNumber(twilioPhoneNumber),
            //     formatSmsMessage(notification)
            // ).create();

            log.info("SMS sent successfully to: {}", phoneNumber);
            return CompletableFuture.completedFuture(true);

        } catch (Exception e) {
            log.error("Failed to send SMS to: {}", phoneNumber, e);
            return CompletableFuture.completedFuture(false);
        }
    }

    /**
     * Send bulk SMS notifications
     */
    @Async
    public CompletableFuture<Integer> sendBulkSMS(java.util.List<String> phoneNumbers, Notification notification) {
        int successCount = 0;

        for (String phoneNumber : phoneNumbers) {
            try {
                sendSMS(phoneNumber, notification).get();
                successCount++;
            } catch (Exception e) {
                log.error("Failed to send SMS to: {}", phoneNumber, e);
            }
        }

        log.info("Bulk SMS completed. Sent {} out of {} messages", successCount, phoneNumbers.size());
        return CompletableFuture.completedFuture(successCount);
    }

    /**
     * Format SMS message (limit to 160 characters for single SMS)
     */
    private String formatSmsMessage(Notification notification) {
        String message = notification.getTitle() + ": " + notification.getMessage();

        // Truncate if too long (SMS limit is typically 160 characters)
        if (message.length() > 160) {
            message = message.substring(0, 157) + "...";
        }

        return message;
    }

    /**
     * Validate phone number format
     */
    private boolean isValidPhoneNumber(String phoneNumber) {
        // Simple validation - in production use more sophisticated validation
        return phoneNumber != null &&
                phoneNumber.matches("^\\+?[1-9]\\d{1,14}$");
    }
}
