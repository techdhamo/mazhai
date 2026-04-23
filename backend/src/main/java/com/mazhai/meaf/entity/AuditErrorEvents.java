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
 * Audit Error Events - Detailed error tracking
 */
@Entity
@Table(name = "audit_error_events", indexes = {
    @Index(name = "idx_audit_error_events_audit_id", columnList = "audit_id"),
    @Index(name = "idx_audit_error_events_type", columnList = "error_type"),
    @Index(name = "idx_audit_error_events_category", columnList = "error_category"),
    @Index(name = "idx_audit_error_events_severity", columnList = "error_severity"),
    @Index(name = "idx_audit_error_events_status", columnList = "resolution_status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditErrorEvents {

    @Id
    @Column(name = "error_id", columnDefinition = "UUID")
    private String errorId;

    @Column(name = "audit_id", nullable = false, columnDefinition = "UUID")
    private String auditId;

    @Column(name = "error_type", nullable = false, length = 100)
    private String errorType;

    @Column(name = "error_message", nullable = false, columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "error_code", length = 50)
    private String errorCode;

    @Column(name = "error_stack_trace", columnDefinition = "TEXT")
    private String errorStackTrace;

    @Column(name = "error_context", columnDefinition = "JSONB")
    private String errorContext;

    @Column(name = "error_category", nullable = false, length = 50)
    private String errorCategory;

    @Column(name = "error_severity", nullable = false, length = 20)
    private String errorSeverity;

    @Column(name = "error_impact", length = 50)
    private String errorImpact;

    @Column(name = "error_root_cause", columnDefinition = "TEXT")
    private String errorRootCause;

    @Column(name = "occurrence_count")
    private Integer occurrenceCount;

    @Column(name = "first_occurrence")
    @CreationTimestamp
    private ZonedDateTime firstOccurrence;

    @Column(name = "last_occurrence")
    @UpdateTimestamp
    private ZonedDateTime lastOccurrence;

    @Column(name = "resolution_status", length = 20)
    private String resolutionStatus;

    @Column(name = "resolution_notes", columnDefinition = "TEXT")
    private String resolutionNotes;

    @Column(name = "resolved_by", columnDefinition = "UUID")
    private String resolvedBy;

    @Column(name = "resolved_at")
    private ZonedDateTime resolvedAt;

    @Column(name = "service_name", length = 100)
    private String serviceName;

    @Column(name = "service_version", length = 50)
    private String serviceVersion;

    @Column(name = "environment", length = 20)
    private String environment;

    @Column(name = "users_affected")
    private Integer usersAffected;

    @Column(name = "sessions_affected")
    private Integer sessionsAffected;

    @Column(name = "estimated_impact_duration_minutes")
    private Integer estimatedImpactDurationMinutes;

    @Column(name = "http_status_code")
    private Integer httpStatusCode;

    @Column(name = "http_method", length = 10)
    private String httpMethod;

    @Column(name = "request_endpoint", length = 500)
    private String requestEndpoint;

    @Column(name = "request_size_bytes")
    private Integer requestSizeBytes;

    @Column(name = "response_size_bytes")
    private Integer responseSizeBytes;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
