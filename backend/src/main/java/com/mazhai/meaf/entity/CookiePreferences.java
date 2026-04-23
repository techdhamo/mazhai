package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.ZonedDateTime;

/**
 * Cookie Preferences - User cookie preferences
 */
@Entity
@Table(name = "cookie_preferences", indexes = {
    @Index(name = "idx_cookie_preferences_user_id", columnList = "user_id"),
    @Index(name = "idx_cookie_preferences_session_id", columnList = "session_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CookiePreferences {

    @Id
    @Column(name = "preference_id", columnDefinition = "UUID")
    private String preferenceId;

    @Column(name = "user_id", columnDefinition = "UUID")
    private String userId;

    @Column(name = "session_id", length = 255)
    private String sessionId;

    @Column(name = "essential_cookies")
    private Boolean essentialCookies;

    @Column(name = "analytics_cookies")
    private Boolean analyticsCookies;

    @Column(name = "marketing_cookies")
    private Boolean marketingCookies;

    @Column(name = "functional_cookies")
    private Boolean functionalCookies;

    @Column(name = "social_cookies")
    private Boolean socialCookies;

    @Column(name = "preference_source", length = 50)
    private String preferenceSource;

    @Column(name = "last_updated")
    @UpdateTimestamp
    private ZonedDateTime lastUpdated;

    @Column(name = "expires_at")
    private ZonedDateTime expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
