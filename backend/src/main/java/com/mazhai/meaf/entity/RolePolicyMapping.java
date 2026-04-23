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
 * Role Policy Mapping - Advanced role-based policy assignments
 */
@Entity
@Table(name = "role_policy_mapping", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"role_id", "policy_id"}),
    indexes = {
        @Index(name = "idx_role_policy_mapping_role_id", columnList = "role_id"),
        @Index(name = "idx_role_policy_mapping_policy_id", columnList = "policy_id"),
        @Index(name = "idx_role_policy_mapping_active", columnList = "is_active")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RolePolicyMapping {

    @Id
    @Column(name = "mapping_id", columnDefinition = "UUID")
    private String mappingId;

    @Column(name = "role_id", nullable = false, length = 50)
    private String roleId;

    @Column(name = "policy_id", nullable = false, columnDefinition = "UUID")
    private String policyId;

    @Column(name = "mapping_type", nullable = false, length = 20)
    private String mappingType;

    @Column(name = "mapping_conditions", columnDefinition = "JSONB")
    private String mappingConditions;

    @Column(name = "priority")
    private Integer priority;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "effective_from")
    @CreationTimestamp
    private ZonedDateTime effectiveFrom;

    @Column(name = "effective_until")
    private ZonedDateTime effectiveUntil;

    @Column(name = "created_by", columnDefinition = "UUID")
    private String createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
