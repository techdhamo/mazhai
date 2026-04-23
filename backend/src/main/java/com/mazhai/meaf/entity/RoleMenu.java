package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.ZonedDateTime;

/**
 * Role Menu - Defines menu items accessible to each role
 * Enables dynamic menu generation based on user roles and entitlements
 */
@Entity
@Table(name = "role_menu", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"role_id", "menu_key"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "menu_id")
    private String menuId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private RoleMaster role;

    @Column(name = "menu_key", nullable = false, length = 100)
    private String menuKey; // e.g., "tools", "tutorials", "admin", "author"

    @Column(name = "menu_name", nullable = false, length = 100)
    private String menuName;

    @Column(name = "menu_description", columnDefinition = "TEXT")
    private String menuDescription;

    @Column(name = "menu_type", nullable = false, length = 20)
    private String menuType; // MAIN, SUB, ACTION, ADMIN

    @Column(name = "parent_menu_key", length = 100)
    private String parentMenuKey; // For hierarchical menu structure

    @Column(name = "menu_path", length = 500)
    private String menuPath; // e.g., "/tools", "/tutorials/create", "/admin/users"

    @Column(name = "menu_icon", length = 100)
    private String menuIcon; // Icon identifier for UI

    @Column(name = "menu_order")
    private Integer menuOrder; // Display order

    @Column(name = "is_visible", nullable = false)
    private Boolean isVisible = true;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "access_conditions", columnDefinition = "TEXT")
    private String accessConditions; // JSON conditions for menu visibility

    @Column(name = "menu_properties", columnDefinition = "JSON")
    private String menuProperties; // Additional menu properties

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;
}
