package com.mazhai.notification.controller;

import com.mazhai.meaf.entity.UserMaster;
import com.mazhai.meaf.repository.UserMasterRepository;
import com.mazhai.security.service.JwtTokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.SecureDigestAlgorithm;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Notification Controller for email subscriptions and unsubscriptions
 */
@RestController
@RequestMapping("/api/v1/notification")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"https://mazhai.org", "http://localhost:3000"}, allowCredentials = "true")
public class NotificationController {

    private final UserMasterRepository userMasterRepository;
    private final JwtTokenService jwtTokenService;
    
    @Value("${notification.unsubscribe.secret}")
    private String unsubscribeSecret;

    /**
     * Generate unsubscribe token for user
     */
    @GetMapping("/unsubscribe-token")
    public ResponseEntity<Map<String, String>> generateUnsubscribeToken(@RequestParam UUID userId) {
        try {
            UserMaster user = userMasterRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

            String token = generateUnsubscribeJWT(user);
            
            return ResponseEntity.ok(Map.of(
                "token", token,
                "unsubscribeUrl", "https://api.mazhai.org/v1/auth/unsubscribe?token=" + token
            ));
        } catch (Exception e) {
            log.error("Failed to generate unsubscribe token for user: {}", userId, e);
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to generate unsubscribe token"));
        }
    }

    /**
     * Unsubscribe user from emails using JWT token
     */
    @GetMapping("/unsubscribe")
    public ResponseEntity<Map<String, Object>> unsubscribe(@RequestParam String token, HttpServletRequest request) {
        try {
            // Validate JWT token
            Claims claims = validateUnsubscribeToken(token);
            UUID userId = UUID.fromString(claims.getSubject());
            
            UserMaster user = userMasterRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

            // Update user preferences
            user.setEmailConsent(false);
            user.setNotificationConsent(false);
            user.setUnsubscribedAt(java.time.ZonedDateTime.now());
            
            userMasterRepository.save(user);

            log.info("User {} unsubscribed from emails via token", user.getEmail());

            // Return success response
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "You have been successfully unsubscribed from all emails");
            response.put("userEmail", user.getEmail());
            response.put("unsubscribedAt", user.getUnsubscribedAt());
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to process unsubscribe request", e);
            return ResponseEntity.badRequest()
                .body(Map.of(
                    "success", false,
                    "error", "Invalid or expired unsubscribe link"
                ));
        }
    }

    /**
     * Update user notification preferences
     */
    @PostMapping("/preferences")
    public ResponseEntity<Map<String, Object>> updatePreferences(
            @RequestBody Map<String, Boolean> preferences,
            @RequestHeader("Authorization") String authHeader) {
        
        try {
            // Extract user from JWT token
            String token = authHeader.replace("Bearer ", "");
            UUID userId = jwtTokenService.extractUserId(token);
            
            UserMaster user = userMasterRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

            // Update preferences
            if (preferences.containsKey("emailConsent")) {
                user.setEmailConsent(preferences.get("emailConsent"));
            }
            
            if (preferences.containsKey("notificationConsent")) {
                user.setNotificationConsent(preferences.get("notificationConsent"));
            }

            // If user unsubscribes from emails, set unsubscribed timestamp
            if (!user.getEmailConsent()) {
                user.setUnsubscribedAt(java.time.ZonedDateTime.now());
            } else {
                user.setUnsubscribedAt(null); // Clear unsubscribed timestamp if re-enabling
            }

            userMasterRepository.save(user);

            log.info("Updated notification preferences for user: {}", user.getEmail());

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Notification preferences updated successfully",
                "emailConsent", user.getEmailConsent(),
                "notificationConsent", user.getNotificationConsent()
            ));

        } catch (Exception e) {
            log.error("Failed to update notification preferences", e);
            return ResponseEntity.badRequest()
                .body(Map.of(
                    "success", false,
                    "error", "Failed to update preferences: " + e.getMessage()
                ));
        }
    }

    /**
     * Get current user notification preferences
     */
    @GetMapping("/preferences")
    public ResponseEntity<Map<String, Object>> getPreferences(
            @RequestHeader("Authorization") String authHeader) {
        
        try {
            String token = authHeader.replace("Bearer ", "");
            UUID userId = jwtTokenService.extractUserId(token);
            
            UserMaster user = userMasterRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

            return ResponseEntity.ok(Map.of(
                "emailConsent", user.getEmailConsent(),
                "notificationConsent", user.getNotificationConsent(),
                "unsubscribedAt", user.getUnsubscribedAt()
            ));

        } catch (Exception e) {
            log.error("Failed to get notification preferences", e);
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to get preferences"));
        }
    }

    /**
     * Generate JWT token for unsubscribe functionality
     */
    private String generateUnsubscribeJWT(UserMaster user) {
        Key key = Keys.hmacShaKeyFor(unsubscribeSecret.getBytes());
        
        return Jwts.builder()
            .subject(user.getUserId().toString())
            .claim("email", user.getEmail())
            .claim("type", "unsubscribe")
            .issuedAt(Date.from(Instant.now()))
            .expiration(Date.from(Instant.now().plus(30, ChronoUnit.DAYS))) // 30 days expiry
            .signWith(key)
            .compact();
    }

    /**
     * Validate unsubscribe JWT token
     */
    private Claims validateUnsubscribeToken(String token) {
        Key key = Keys.hmacShaKeyFor(unsubscribeSecret.getBytes());
        
        return Jwts.parser()
            .setSigningKey(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}
