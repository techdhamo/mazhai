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
 * User Policy Assignment - Direct policy assignments to users
 */
@Entity
@Table(name = "user_policy_assignment", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "policy_id"}),
    indexes = {
        @Index(name = "idx_user_policy_assignment_user_id", columnList = "user_id"),
        @Index(name = "idx_user_policy_assignment_policy_id", columnList = "policy_id"),
        @Index(name = "idx_user_policy_assignment_active", columnList = "is_active")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPolicyAssignment {

    @Id
    @Column(name = "assignment_id", columnDefinition = "UUID")
    private String assignmentId;

    @Column(name = "user_id", nullable = false, columnDefinition = "UUID")
    private String userId;

    @Column(name = "policy_id", nullable = false, columnDefinition = "UUID")
    private String policyId;

    @Column(name = "assignment_type", nullable = false, length = 20)
    private String assignmentType;

    @Column(name = "assignment_conditions", columnDefinition = "JSONB")
    private String assignmentConditions;

    @Column(name = "priority")
    private Integer priority;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "effective_from")
    @CreationTimestamp
    private ZonedDateTime effectiveFrom;

    @Column(name = "effective_until")
    private ZonedDateTime effectiveUntil;

    @Column(name = "assigned_by", columnDefinition = "UUID")
    private String assignedBy;

    @Column(name = "assignment_reason")
    private String assignmentReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
