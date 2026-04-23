package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;

/**
 * Policy Audit Trail - Comprehensive policy audit logging
 */
@Entity
@Table(name = "policy_audit_trail", indexes = {
    @Index(name = "idx_policy_audit_trail_policy_id", columnList = "policy_id"),
    @Index(name = "idx_policy_audit_trail_user_id", columnList = "user_id"),
    @Index(name = "idx_policy_audit_trail_role_id", columnList = "role_id"),
    @Index(name = "idx_policy_audit_trail_action", columnList = "action_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyAuditTrail {

    @Id
    @Column(name = "audit_id", columnDefinition = "UUID")
    private String auditId;

    @Column(name = "policy_id", columnDefinition = "UUID")
    private String policyId;

    @Column(name = "user_id", columnDefinition = "UUID")
    private String userId;

    @Column(name = "role_id", length = 50)
    private String roleId;

    @Column(name = "action_type", nullable = false, length = 50)
    private String actionType;

    @Column(name = "action_details", nullable = false, columnDefinition = "JSONB")
    private String actionDetails;

    @Column(name = "evaluation_result", columnDefinition = "JSONB")
    private String evaluationResult;

    @Column(name = "decision", length = 20)
    private String decision;

    @Column(name = "decision_reason")
    private String decisionReason;

    @Column(name = "processing_time_ms")
    private Integer processingTimeMs;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;
}
