package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Master Audit Entity - Comprehensive Activity Logging
 * Tracks all user activities: guest visits, logins, registrations, tool usage, content interactions
 */
@Entity
@Table(name = "audit_master", indexes = {
    @Index(name = "idx_audit_user_id", columnList = "user_id"),
    @Index(name = "idx_audit_session_id", columnList = "session_id"),
    @Index(name = "idx_audit_activity_type", columnList = "activity_type"),
    @Index(name = "idx_audit_activity_category", columnList = "activity_category"),
    @Index(name = "idx_audit_entity_type", columnList = "entity_type"),
    @Index(name = "idx_audit_created_at", columnList = "created_at"),
    @Index(name = "idx_audit_ip_address", columnList = "ip_address"),
    @Index(name = "idx_audit_result", columnList = "result"),
    @Index(name = "idx_audit_risk_score", columnList = "risk_score")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "audit_id")
    private UUID auditId;

    // User identification (null for guests)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserMaster user;

    @Column(name = "session_id", length = 255)
    private String sessionId; // For guest tracking

    // Core activity information
    @Column(name = "activity_type", nullable = false, length = 50)
    private String activityType; // GUEST_VISIT, LOGIN, REGISTER, TOOL_USAGE, CONTENT_VIEW, etc.

    @Column(name = "activity_category", nullable = false, length = 30)
    private String activityCategory; // AUTH, TOOLS, CONTENT, SYSTEM

    @Column(name = "activity_subcategory", length = 50)
    private String activitySubcategory; // Specific sub-activities

    // Entity information
    @Column(name = "entity_type", length = 50)
    private String entityType; // USER, TOOL, BLOG, TUTORIAL, PRODUCT

    @Column(name = "entity_id", length = 255)
    private String entityId; // ID of the entity

    @Column(name = "entity_name", length = 255)
    private String entityName; // Human-readable name

    // Activity details
    @Column(name = "action", nullable = false, length = 100)
    private String action; // Primary action performed

    @Column(name = "description", columnDefinition = "TEXT")
    private String description; // Detailed description

    @Column(name = "result", length = 20)
    private String result; // SUCCESS, FAILURE, PARTIAL, ERROR

    // Primary attributes (activity-specific)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "primary_attributes", columnDefinition = "jsonb")
    private String primaryAttributes;

    // Secondary attributes
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "secondary_attributes", columnDefinition = "jsonb")
    private String secondaryAttributes;

    // Standard metadata
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @Column(name = "device_fingerprint", length = 255)
    private String deviceFingerprint;

    @Column(name = "referrer", length = 500)
    private String referrer;

    // Geographic information
    @Column(name = "country", length = 2)
    private String country; // ISO country code

    @Column(name = "region", length = 100)
    private String region;

    @Column(name = "city", length = 100)
    private String city;

    // Timing information
    @Column(name = "duration_ms")
    private Integer durationMs; // Activity duration in milliseconds

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private ZonedDateTime createdAt;

    // System information
    @Column(name = "server_instance", length = 100)
    private String serverInstance;

    @Column(name = "request_id", length = 255)
    private String requestId;

    // Security and compliance
    @Column(name = "risk_score")
    private Integer riskScore; // 0-100 risk assessment

    @Column(name = "compliance_flags", columnDefinition = "TEXT[]")
    private String[] complianceFlags; // GDPR, CCPA, etc. flags

    // Performance metrics
    @Column(name = "response_time_ms")
    private Integer responseTimeMs;

    @Column(name = "memory_usage_mb")
    private Integer memoryUsageMb;

    @Column(name = "cpu_usage_percent", precision = 5, scale = 2)
    private Double cpuUsagePercent;

    // Business metrics
    @Column(name = "tier_at_time", length = 20)
    private String tierAtTime; // User's tier during activity

    @Column(name = "entitlements_used", columnDefinition = "TEXT[]")
    private String[] entitlementsUsed; // Entitlements utilized
}
