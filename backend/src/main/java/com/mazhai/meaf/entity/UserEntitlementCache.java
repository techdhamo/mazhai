package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;

/**
 * User Entitlement Cache - Cached entitlement evaluation results
 */
@Entity
@Table(name = "user_entitlement_cache", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "entitlement_path"}),
    indexes = {
        @Index(name = "idx_user_entitlement_cache_user_id", columnList = "user_id"),
        @Index(name = "idx_user_entitlement_cache_path", columnList = "entitlement_path"),
        @Index(name = "idx_user_entitlement_cache_expires", columnList = "expires_at")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntitlementCache {

    @Id
    @Column(name = "cache_id", columnDefinition = "UUID")
    private String cacheId;

    @Column(name = "user_id", nullable = false, columnDefinition = "UUID")
    private String userId;

    @Column(name = "tier_id", nullable = false)
    private Integer tierId;

    @Column(name = "entitlement_path", nullable = false)
    private String entitlementPath;

    @Column(name = "is_allowed", nullable = false)
    private Boolean isAllowed;

    @Column(name = "attribute_value", columnDefinition = "JSONB")
    private String attributeValue;

    @Column(name = "expires_at", nullable = false)
    private ZonedDateTime expiresAt;

    @Column(name = "created_at", nullable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;
}
