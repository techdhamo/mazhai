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
 * Policy Master - Central policy definitions and rules
 */
@Entity
@Table(name = "policy_master", indexes = {
    @Index(name = "idx_policy_master_type", columnList = "policy_type"),
    @Index(name = "idx_policy_master_level", columnList = "policy_level"),
    @Index(name = "idx_policy_master_active", columnList = "is_active")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyMaster {

    @Id
    @Column(name = "policy_id", columnDefinition = "UUID")
    private String policyId;

    @Column(name = "policy_name", nullable = false, length = 100)
    private String policyName;

    @Column(name = "policy_code", nullable = false, unique = true, length = 50)
    private String policyCode;

    @Column(name = "policy_description", columnDefinition = "TEXT")
    private String policyDescription;

    @Column(name = "policy_type", nullable = false, length = 30)
    private String policyType;

    @Column(name = "policy_level", nullable = false, length = 20)
    private String policyLevel;

    @Column(name = "priority")
    private Integer priority;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "is_system_policy")
    private Boolean isSystemPolicy;

    @Column(name = "effective_from")
    @CreationTimestamp
    private ZonedDateTime effectiveFrom;

    @Column(name = "effective_until")
    private ZonedDateTime effectiveUntil;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
