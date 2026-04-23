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
 * User Behavior Profile - Tracks user behavior patterns
 */
@Entity
@Table(name = "user_behavior_profile", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "behavior_type"}),
    indexes = {
        @Index(name = "idx_user_behavior_profile_user_id", columnList = "user_id"),
        @Index(name = "idx_user_behavior_profile_type", columnList = "behavior_type")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserBehaviorProfile {

    @Id
    @Column(name = "behavior_id", columnDefinition = "UUID")
    private String behaviorId;

    @Column(name = "user_id", nullable = false, columnDefinition = "UUID")
    private String userId;

    @Column(name = "behavior_type", nullable = false, length = 50)
    private String behaviorType;

    @Column(name = "behavior_data", nullable = false, columnDefinition = "JSONB")
    private String behaviorData;

    @Column(name = "confidence_score")
    private Double confidenceScore;

    @Column(name = "last_analyzed")
    @UpdateTimestamp
    private ZonedDateTime lastAnalyzed;

    @Column(name = "analysis_window_days")
    private Integer analysisWindowDays;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
