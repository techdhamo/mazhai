package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.ZonedDateTime;
import java.util.List;

/**
 * Role Master - Extensible role definitions for Mazhai ecosystem
 * Supports both subscription tiers (GUEST, FREE, PRO) and non-subscription roles (AUTHOR, BOT, ADMIN, TUTOR, SEEKER)
 */
@Entity
@Table(name = "role_master", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"slug"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "role_id")
    private String roleId;

    @Column(name = "slug", nullable = false, unique = true, length = 50)
    private String slug;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "role_type", nullable = false, length = 20)
    private String roleType; // SUBSCRIPTION, FUNCTIONAL, SYSTEM

    @Column(name = "level", nullable = false)
    private Integer level; // Higher number = more privileges

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_system_role", nullable = false)
    private Boolean isSystemRole = false; // System roles cannot be deleted

    @Column(name = "max_requests_per_hour")
    private Integer maxRequestsPerHour;

    @Column(name = "custom_properties", columnDefinition = "JSON")
    private String customProperties; // Additional role-specific properties

    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<RoleEntitlement> entitlements;

    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<RoleMenu> menus;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;
}
