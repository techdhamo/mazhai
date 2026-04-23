package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.ZonedDateTime;

/**
 * Role Entitlement - Defines specific privileges for each role
 * Extensible privilege system supporting various types of access rights
 */
@Entity
@Table(name = "role_entitlement", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"role_id", "entitlement_key"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleEntitlement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "entitlement_id")
    private String entitlementId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private RoleMaster role;

    @Column(name = "entitlement_key", nullable = false, length = 100)
    private String entitlementKey; // e.g., "tools.hash-generator.generate", "tutorials.create"

    @Column(name = "entitlement_name", nullable = false, length = 100)
    private String entitlementName;

    @Column(name = "entitlement_description", columnDefinition = "TEXT")
    private String entitlementDescription;

    @Column(name = "entitlement_type", nullable = false, length = 20)
    private String entitlementType; // READ, WRITE, EXECUTE, ADMIN, SYSTEM

    @Column(name = "resource_type", nullable = false, length = 50)
    private String resourceType; // API, UI_FEATURE, DATA, SYSTEM

    @Column(name = "resource_path", length = 500)
    private String resourcePath; // e.g., "/api/tools/hash-generator", "/tools/hash-generator"

    @Column(name = "is_granted", nullable = false)
    private Boolean isGranted = true;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "conditions", columnDefinition = "TEXT")
    private String conditions; // JSON conditions for granting access

    @Column(name = "restrictions", columnDefinition = "TEXT")
    private String restrictions; // JSON restrictions (rate limits, quotas, etc.)

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;
}
