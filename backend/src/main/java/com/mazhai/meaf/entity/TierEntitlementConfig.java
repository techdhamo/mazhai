package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Tier Entitlement Config - Policy Engine
 */
@Entity
@Table(name = "tier_entitlement_config", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"tier_id", "entitlement_type", "entitlement_ref_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TierEntitlementConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private TierMaster tier;

    @Column(name = "entitlement_type", nullable = false, length = 20)
    private String entitlementType; // DOMAIN, PRODUCT, SUBPRODUCT, SCREEN, LAYOUT, FEATURE, FUNCTION, ATTRIBUTE

    @Column(name = "entitlement_ref_id", nullable = false)
    private UUID entitlementRefId;

    @Column(name = "is_enabled", nullable = false)
    private Boolean isEnabled = true;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "attribute_value", columnDefinition = "jsonb")
    private Map<String, Object> attributeValue;

    @Column(name = "priority")
    private Integer priority = 0;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;
}
