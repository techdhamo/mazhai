package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;

/**
 * Policy Conflict Resolution - Policy conflict tracking and resolution
 */
@Entity
@Table(name = "policy_conflict_resolution", indexes = {
    @Index(name = "idx_policy_conflict_resolution_user_id", columnList = "user_id"),
    @Index(name = "idx_policy_conflict_resolution_path", columnList = "meaf_path"),
    @Index(name = "idx_policy_conflict_resolution_resolved", columnList = "is_resolved")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyConflictResolution {

    @Id
    @Column(name = "conflict_id", columnDefinition = "UUID")
    private String conflictId;

    @Column(name = "user_id", columnDefinition = "UUID")
    private String userId;

    @Column(name = "meaf_path", nullable = false)
    private String meafPath;

    @Column(name = "conflicting_policies", nullable = false, columnDefinition = "JSONB")
    private String conflictingPolicies;

    @Column(name = "conflict_type", nullable = false, length = 50)
    private String conflictType;

    @Column(name = "conflict_description")
    private String conflictDescription;

    @Column(name = "resolution_strategy", length = 50)
    private String resolutionStrategy;

    @Column(name = "resolution_result", columnDefinition = "JSONB")
    private String resolutionResult;

    @Column(name = "resolved_by", columnDefinition = "UUID")
    private String resolvedBy;

    @Column(name = "resolved_at")
    private ZonedDateTime resolvedAt;

    @Column(name = "is_resolved")
    private Boolean isResolved;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;
}
