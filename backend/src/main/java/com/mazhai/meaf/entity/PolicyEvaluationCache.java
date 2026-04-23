package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;

/**
 * Policy Evaluation Cache - Cached policy evaluation results
 */
@Entity
@Table(name = "policy_evaluation_cache", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"cache_key"}),
    indexes = {
        @Index(name = "idx_policy_evaluation_cache_key", columnList = "cache_key"),
        @Index(name = "idx_policy_evaluation_cache_user_id", columnList = "user_id"),
        @Index(name = "idx_policy_evaluation_cache_expires", columnList = "expires_at")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyEvaluationCache {

    @Id
    @Column(name = "cache_id", columnDefinition = "UUID")
    private String cacheId;

    @Column(name = "cache_key", nullable = false, unique = true, length = 255)
    private String cacheKey;

    @Column(name = "user_id", columnDefinition = "UUID")
    private String userId;

    @Column(name = "policy_id", columnDefinition = "UUID")
    private String policyId;

    @Column(name = "meaf_path")
    private String meafPath;

    @Column(name = "evaluation_result", nullable = false, columnDefinition = "JSONB")
    private String evaluationResult;

    @Column(name = "evaluation_score")
    private Double evaluationScore;

    @Column(name = "evaluated_at")
    @CreationTimestamp
    private ZonedDateTime evaluatedAt;

    @Column(name = "expires_at", nullable = false)
    private ZonedDateTime expiresAt;

    @Column(name = "cache_hit_count")
    private Integer cacheHitCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;
}
