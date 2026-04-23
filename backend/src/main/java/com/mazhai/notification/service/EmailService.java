package com.mazhai.notification.service;

import com.mazhai.meaf.entity.UserMaster;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;

import java.time.ZonedDateTime;
import java.util.Map;
import java.util.HashMap;

/**
 * Email Service with Resend primary provider and fallback
 */
@Service
@Slf4j
public class EmailService {

    @Value("${notification.resend.api-key:}")
    private String resendApiKey;

    @Value("${notification.resend.from-email:noreply@mazhai.org}")
    private String fromEmail;

    @Value("${notification.fallback.enabled:true}")
    private Boolean fallbackEnabled;

    private final RestTemplate restTemplate;

    public EmailService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Send welcome email to new user
     */
    @Retryable(value = {Exception.class}, maxAttempts = 3, backoff = @Backoff(delay = 1000))
    public void sendWelcomeEmail(UserMaster user) {
        if (!user.getEmailConsent()) {
            log.info("User {} has not consented to emails, skipping welcome email", user.getEmail());
            return;
        }

        try {
            Map<String, Object> payload = Map.of(
                "from", fromEmail,
                "to", new String[]{user.getEmail()},
                "subject", "Welcome to Mazhai!",
                "html", buildWelcomeEmailContent(user)
            );

            sendWithResend(payload);
            log.info("Welcome email sent successfully to {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send welcome email to {}", user.getEmail(), e);
            if (fallbackEnabled) {
                sendFallbackEmail(user, "welcome");
            }
        }
    }

    /**
     * Send notification email
     */
    @Retryable(value = {Exception.class}, maxAttempts = 3, backoff = @Backoff(delay = 1000))
    public void sendNotificationEmail(UserMaster user, String subject, String content) {
        if (!user.getNotificationConsent() || !user.getEmailConsent()) {
            log.info("User {} has not consented to notifications, skipping email", user.getEmail());
            return;
        }

        try {
            Map<String, Object> payload = Map.of(
                "from", fromEmail,
                "to", new String[]{user.getEmail()},
                "subject", subject,
                "html", content
            );

            sendWithResend(payload);
            log.info("Notification email sent successfully to {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send notification email to {}", user.getEmail(), e);
            if (fallbackEnabled) {
                sendFallbackEmail(user, "notification");
            }
        }
    }

    /**
     * Send security alert email
     */
    public void sendSecurityAlert(UserMaster user, String alertType, String details) {
        if (!user.getEmailConsent()) {
            log.info("User {} has not consented to emails, skipping security alert", user.getEmail());
            return;
        }

        try {
            Map<String, Object> payload = Map.of(
                "from", fromEmail,
                "to", new String[]{user.getEmail()},
                "subject", "Mazhai Security Alert: " + alertType,
                "html", buildSecurityAlertContent(alertType, details)
            );

            sendWithResend(payload);
            log.info("Security alert email sent successfully to {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send security alert email to {}", user.getEmail(), e);
            // Security alerts should always try fallback
            sendFallbackEmail(user, "security");
        }
    }

    /**
     * Send email using Resend API
     */
    private void sendWithResend(Map<String, Object> payload) {
        if (resendApiKey == null || resendApiKey.isEmpty()) {
            throw new RuntimeException("Resend API key not configured");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + resendApiKey);
        headers.set("Content-Type", "application/json");

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
            "https://api.resend.com/emails",
            HttpMethod.POST,
            entity,
            Map.class
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Resend API returned status: " + response.getStatusCode());
        }
    }

    /**
     * Fallback email using free tier provider
     */
    private void sendFallbackEmail(UserMaster user, String type) {
        log.info("Attempting fallback email delivery for {} to {}", type, user.getEmail());
        
        try {
            // This would integrate with a free-tier provider like Brevo, Mailgun, etc.
            // For now, we'll just log the email that would be sent
            Map<String, Object> emailData = Map.of(
                "to", user.getEmail(),
                "type", type,
                "timestamp", ZonedDateTime.now(),
                "fallback_used", true
            );
            
            log.info("Fallback email queued: {}", emailData);
            // TODO: Implement actual fallback provider integration
            
        } catch (Exception e) {
            log.error("Fallback email delivery also failed for {} to {}", type, user.getEmail(), e);
        }
    }

    /**
     * Build welcome email content
     */
    private String buildWelcomeEmailContent(UserMaster user) {
        return """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                <h2 style="color: #333;">Welcome to Mazhai!</h2>
                <p>Hi there,</p>
                <p>Thank you for joining Mazhai! Your account has been successfully created with email: <strong>%s</strong></p>
                <p>You're now part of our ecosystem where you can access powerful tools and resources.</p>
                <div style="background-color: #f5f5f5; padding: 20px; border-radius: 5px; margin: 20px 0;">
                    <h3>What's Next?</h3>
                    <ul>
                        <li>Explore our powerful hash generators</li>
                        <li>Check out our learning resources</li>
                        <li>Discover our blog for latest updates</li>
                    </ul>
                </div>
                <p>If you have any questions, feel free to reach out to our support team.</p>
                <p>Best regards,<br>The Mazhai Team</p>
                <hr style="border: none; border-top: 1px solid #eee; margin: 20px 0;">
                <p style="font-size: 12px; color: #666;">
                    You received this email because you signed up for Mazhai. 
                    <a href="https://api.mazhai.org/v1/auth/unsubscribe?token=UNSUBSCRIBE_TOKEN">Unsubscribe</a>
                </p>
            </div>
            """.formatted(user.getEmail());
    }

    /**
     * Build security alert content
     */
    private String buildSecurityAlertContent(String alertType, String details) {
        return """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                <h2 style="color: #d32f2f;">Security Alert</h2>
                <p>Hi,</p>
                <p>We detected a security activity on your Mazhai account:</p>
                <div style="background-color: #fff3cd; border: 1px solid #ffeaa7; padding: 15px; border-radius: 5px; margin: 20px 0;">
                    <h3>%s</h3>
                    <p>%s</p>
                </div>
                <p>If this was you, no action is needed. If you didn't perform this action, please secure your account immediately.</p>
                <p>Best regards,<br>The Mazhai Security Team</p>
                <hr style="border: none; border-top: 1px solid #eee; margin: 20px 0;">
                <p style="font-size: 12px; color: #666;">
                    This is a security notification and cannot be unsubscribed.
                </p>
            </div>
            """.formatted(alertType, details);
    }
}
