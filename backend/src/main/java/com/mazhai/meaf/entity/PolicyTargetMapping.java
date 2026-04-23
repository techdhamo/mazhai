package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;

/**
 * Policy Target Mapping - Maps policies to MEAF hierarchy levels
 */
@Entity
@Table(name = "policy_target_mapping", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"policy_id", "target_type", "target_id"}),
    indexes = {
        @Index(name = "idx_policy_target_mapping_policy_id", columnList = "policy_id"),
        @Index(name = "idx_policy_target_mapping_target", columnList = "target_type, target_id")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyTargetMapping {

    @Id
    @Column(name = "mapping_id", columnDefinition = "UUID")
    private String mappingId;

    @Column(name = "policy_id", nullable = false, columnDefinition = "UUID")
    private String policyId;

    @Column(name = "target_type", nullable = false, length = 20)
    private String targetType;

    @Column(name = "target_id", nullable = false, columnDefinition = "UUID")
    private String targetId;

    @Column(name = "target_path")
    private String targetPath;

    @Column(name = "is_inclusive")
    private Boolean isInclusive;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;
}
