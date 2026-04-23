package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;

/**
 * Cookie Compliance Log - GDPR/CCPA compliance tracking
 */
@Entity
@Table(name = "cookie_compliance_log", indexes = {
    @Index(name = "idx_cookie_compliance_log_user_id", columnList = "user_id"),
    @Index(name = "idx_cookie_compliance_log_timestamp", columnList = "event_timestamp")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CookieComplianceLog {

    @Id
    @Column(name = "log_id", columnDefinition = "UUID")
    private String logId;

    @Column(name = "user_id", columnDefinition = "UUID")
    private String userId;

    @Column(name = "session_id", length = 255)
    private String sessionId;

    @Column(name = "compliance_event", nullable = false, length = 50)
    private String complianceEvent;

    @Column(name = "compliance_type", nullable = false, length = 20)
    private String complianceType;

    @Column(name = "event_timestamp")
    @CreationTimestamp
    private ZonedDateTime eventTimestamp;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "request_details", columnDefinition = "JSONB")
    private String requestDetails;

    @Column(name = "response_details", columnDefinition = "JSONB")
    private String responseDetails;

    @Column(name = "processing_time_ms")
    private Integer processingTimeMs;

    @Column(name = "automated")
    private Boolean automated;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;
}
