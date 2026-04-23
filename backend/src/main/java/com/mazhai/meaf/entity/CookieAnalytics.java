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
 * Cookie Analytics - Aggregated cookie usage statistics
 */
@Entity
@Table(name = "cookie_analytics", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"date", "cookie_id"}),
    indexes = {
        @Index(name = "idx_cookie_analytics_date", columnList = "date"),
        @Index(name = "idx_cookie_analytics_cookie_id", columnList = "cookie_id")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CookieAnalytics {

    @Id
    @Column(name = "analytics_id", columnDefinition = "UUID")
    private String analyticsId;

    @Column(name = "date", nullable = false)
    private String date;

    @Column(name = "cookie_id", nullable = false, columnDefinition = "UUID")
    private String cookieId;

    @Column(name = "cookie_category", nullable = false, length = 50)
    private String cookieCategory;

    @Column(name = "total_events")
    private Long totalEvents;

    @Column(name = "unique_users")
    private Long uniqueUsers;

    @Column(name = "unique_sessions")
    private Long uniqueSessions;

    @Column(name = "consent_accepted_events")
    private Long consentAcceptedEvents;

    @Column(name = "consent_rejected_events")
    private Long consentRejectedEvents;

    @Column(name = "avg_cookie_size_bytes")
    private Double avgCookieSizeBytes;

    @Column(name = "consent_rate")
    private Double consentRate;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
