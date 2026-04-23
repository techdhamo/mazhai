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
 * API Rate Limit - API rate limiting
 */
@Entity
@Table(name = "api_rate_limit", indexes = {
    @Index(name = "idx_api_rate_limit_user_id", columnList = "user_id"),
    @Index(name = "idx_api_rate_limit_tier_id", columnList = "tier_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiRateLimit {

    @Id
    @Column(name = "limit_id", columnDefinition = "UUID")
    private String limitId;

    @Column(name = "user_id", columnDefinition = "UUID")
    private String userId;

    @Column(name = "tier_id")
    private Integer tierId;

    @Column(name = "endpoint", nullable = false, length = 255)
    private String endpoint;

    @Column(name = "requests_per_hour", nullable = false)
    private Integer requestsPerHour;

    @Column(name = "current_requests")
    private Integer currentRequests;

    @Column(name = "reset_time")
    private ZonedDateTime resetTime;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
