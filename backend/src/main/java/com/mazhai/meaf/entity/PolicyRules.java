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
 * Policy Rules - Individual rule statements within policies
 */
@Entity
@Table(name = "policy_rules", indexes = {
    @Index(name = "idx_policy_rules_policy_id", columnList = "policy_id"),
    @Index(name = "idx_policy_rules_action", columnList = "rule_action")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyRules {

    @Id
    @Column(name = "rule_id", columnDefinition = "UUID")
    private String ruleId;

    @Column(name = "policy_id", nullable = false, columnDefinition = "UUID")
    private String policyId;

    @Column(name = "rule_name", nullable = false, length = 100)
    private String ruleName;

    @Column(name = "rule_condition", nullable = false, columnDefinition = "JSONB")
    private String ruleCondition;

    @Column(name = "rule_action", nullable = false, length = 50)
    private String ruleAction;

    @Column(name = "rule_parameters", columnDefinition = "JSONB")
    private String ruleParameters;

    @Column(name = "rule_priority")
    private Integer rulePriority;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
