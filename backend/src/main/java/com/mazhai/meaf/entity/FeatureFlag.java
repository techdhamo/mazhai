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
 * Feature Flag - Dynamic feature control
 */
@Entity
@Table(name = "feature_flag", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"slug"}),
    indexes = {
        @Index(name = "idx_feature_flag_slug", columnList = "slug"),
        @Index(name = "idx_feature_flag_enabled", columnList = "is_enabled")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeatureFlag {

    @Id
    @Column(name = "flag_id", columnDefinition = "UUID")
    private String flagId;

    @Column(name = "slug", nullable = false, unique = true, length = 50)
    private String slug;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "is_enabled")
    private Boolean isEnabled;

    @Column(name = "rollout_percentage")
    private Integer rolloutPercentage;

    @Column(name = "target_tiers", columnDefinition = "INTEGER[]")
    private Integer[] targetTiers;

    @Column(name = "target_roles", columnDefinition = "UUID[]")
    private String[] targetRoles;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
