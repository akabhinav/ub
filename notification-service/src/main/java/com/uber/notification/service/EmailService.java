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
public class EmailService {

    /**
     * Send email notification (simulated)
     * In production, integrate with services like SendGrid, AWS SES, or Mailgun
     */
    @Async
    public CompletableFuture<Boolean> sendEmail(String userEmail, Notification notification) {
        try {
            log.info("Simulating email send to: {}", userEmail);
            log.info("Email Subject: {}", notification.getTitle());
            log.info("Email Body: {}", notification.getMessage());

            // Simulate email sending delay
            Thread.sleep(500);

            // In production, use actual email service:
            // Example with SendGrid:
            // Mail mail = new Mail();
            // mail.setFrom(new Email("noreply@uber.com"));
            // mail.setSubject(notification.getTitle());
            // mail.addContent(new Content("text/html", notification.getMessage()));
            // mail.addPersonalization(new Personalization().addTo(new Email(userEmail)));
            // sendGridClient.send(mail);

            log.info("Email sent successfully to: {}", userEmail);
            return CompletableFuture.completedFuture(true);

        } catch (Exception e) {
            log.error("Failed to send email to: {}", userEmail, e);
            return CompletableFuture.completedFuture(false);
        }
    }

    /**
     * Send email with HTML template
     */
    @Async
    public CompletableFuture<Boolean> sendTemplatedEmail(
            String userEmail, String templateId, Notification notification) {

        try {
            log.info("Simulating templated email send to: {} with template: {}", userEmail, templateId);
            log.info("Template data: {}", notification.getData());

            // Simulate email sending delay
            Thread.sleep(500);

            // In production, use template engine and email service
            log.info("Templated email sent successfully to: {}", userEmail);
            return CompletableFuture.completedFuture(true);

        } catch (Exception e) {
            log.error("Failed to send templated email to: {}", userEmail, e);
            return CompletableFuture.completedFuture(false);
        }
    }

    /**
     * Build HTML email content
     */
    private String buildEmailHtml(Notification notification) {
        return String.format("""
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background-color: #000; color: #fff; padding: 20px; text-align: center; }
                        .content { padding: 20px; background-color: #f4f4f4; }
                        .footer { padding: 10px; text-align: center; font-size: 12px; color: #666; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>%s</h1>
                        </div>
                        <div class="content">
                            <p>%s</p>
                        </div>
                        <div class="footer">
                            <p>&copy; 2025 Uber Technologies Inc. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
                """, notification.getTitle(), notification.getMessage());
    }
}
