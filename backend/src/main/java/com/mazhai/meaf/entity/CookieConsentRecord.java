package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;

/**
 * Cookie Consent Record - User consent tracking
 */
@Entity
@Table(name = "cookie_consent_record", indexes = {
    @Index(name = "idx_cookie_consent_record_user_id", columnList = "user_id"),
    @Index(name = "idx_cookie_consent_record_session_id", columnList = "session_id"),
    @Index(name = "idx_cookie_consent_record_timestamp", columnList = "consent_timestamp")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CookieConsentRecord {

    @Id
    @Column(name = "consent_id", columnDefinition = "UUID")
    private String consentId;

    @Column(name = "user_id", columnDefinition = "UUID")
    private String userId;

    @Column(name = "session_id", length = 255)
    private String sessionId;

    @Column(name = "consent_version", nullable = false, length = 20)
    private String consentVersion;

    @Column(name = "consent_status", nullable = false, length = 20)
    private String consentStatus;

    @Column(name = "consent_timestamp")
    @CreationTimestamp
    private ZonedDateTime consentTimestamp;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "consent_method", length = 50)
    private String consentMethod;

    @Column(name = "gdpr_basis", length = 50)
    private String gdprBasis;

    @Column(name = "withdrawal_reason")
    private String withdrawalReason;

    @Column(name = "legal_notice_version", length = 20)
    private String legalNoticeVersion;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;
}
