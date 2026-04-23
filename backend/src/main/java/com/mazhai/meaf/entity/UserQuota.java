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
 * User Quota - Quota tracking
 */
@Entity
@Table(name = "user_quota", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "quota_type"}),
    indexes = {
        @Index(name = "idx_user_quota_user_id", columnList = "user_id"),
        @Index(name = "idx_user_quota_type", columnList = "quota_type")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserQuota {

    @Id
    @Column(name = "quota_id", columnDefinition = "UUID")
    private String quotaId;

    @Column(name = "user_id", nullable = false, columnDefinition = "UUID")
    private String userId;

    @Column(name = "tier_id", nullable = false)
    private Integer tierId;

    @Column(name = "quota_type", nullable = false, length = 50)
    private String quotaType;

    @Column(name = "current_usage")
    private Integer currentUsage;

    @Column(name = "max_limit", nullable = false)
    private Integer maxLimit;

    @Column(name = "reset_date")
    private ZonedDateTime resetDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
