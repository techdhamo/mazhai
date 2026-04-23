package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;

/**
 * Cookie Usage Event - Real-time cookie usage tracking
 */
@Entity
@Table(name = "cookie_usage_event", indexes = {
    @Index(name = "idx_cookie_usage_event_cookie_id", columnList = "cookie_id"),
    @Index(name = "idx_cookie_usage_event_user_id", columnList = "user_id"),
    @Index(name = "idx_cookie_usage_event_session_id", columnList = "session_id"),
    @Index(name = "idx_cookie_usage_event_timestamp", columnList = "event_timestamp"),
    @Index(name = "idx_cookie_usage_event_type", columnList = "event_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CookieUsageEvent {

    @Id
    @Column(name = "usage_id", columnDefinition = "UUID")
    private String usageId;

    @Column(name = "cookie_id", nullable = false, columnDefinition = "UUID")
    private String cookieId;

    @Column(name = "user_id", columnDefinition = "UUID")
    private String userId;

    @Column(name = "session_id", length = 255)
    private String sessionId;

    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    @Column(name = "event_timestamp")
    @CreationTimestamp
    private ZonedDateTime eventTimestamp;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "referrer", length = 500)
    private String referrer;

    @Column(name = "cookie_value_hash", length = 64)
    private String cookieValueHash;

    @Column(name = "cookie_size_bytes")
    private Integer cookieSizeBytes;

    @Column(name = "domain_used", length = 255)
    private String domainUsed;

    @Column(name = "path_used", length = 255)
    private String pathUsed;

    @Column(name = "consent_verified")
    private Boolean consentVerified;

    @Column(name = "gdpr_compliant")
    private Boolean gdprCompliant;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;
}
