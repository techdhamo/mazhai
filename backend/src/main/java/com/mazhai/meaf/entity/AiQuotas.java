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
 * AI Quotas - AI service quota management
 */
@Entity
@Table(name = "ai_quotas", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "service_type"}),
    indexes = {
        @Index(name = "idx_ai_quotas_user_id", columnList = "user_id"),
        @Index(name = "idx_ai_quotas_service_type", columnList = "service_type")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiQuotas {

    @Id
    @Column(name = "quota_id", columnDefinition = "UUID")
    private String quotaId;

    @Column(name = "user_id", nullable = false, columnDefinition = "UUID")
    private String userId;

    @Column(name = "service_type", nullable = false, length = 50)
    private String serviceType;

    @Column(name = "daily_limit")
    private Integer dailyLimit;

    @Column(name = "monthly_limit")
    private Integer monthlyLimit;

    @Column(name = "daily_usage")
    private Integer dailyUsage;

    @Column(name = "monthly_usage")
    private Integer monthlyUsage;

    @Column(name = "last_reset")
    private ZonedDateTime lastReset;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
