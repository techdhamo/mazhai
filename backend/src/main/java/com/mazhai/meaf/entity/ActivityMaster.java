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
 * Activity Master - Central repository for activity definitions and descriptions
 * Contains predefined activities with their metadata and risk assessments
 */
@Entity
@Table(name = "activity_master", indexes = {
    @Index(name = "idx_activity_master_category", columnList = "activity_category"),
    @Index(name = "idx_activity_master_entity_type", columnList = "entity_type"),
    @Index(name = "idx_activity_master_is_active", columnList = "is_active")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityMaster {

    @Id
    @Column(name = "activity_id", length = 50)
    private String activityId;

    @Column(name = "activity_name", nullable = false, length = 100)
    private String activityName;

    @Column(name = "activity_description", nullable = false, columnDefinition = "TEXT")
    private String activityDescription;

    @Column(name = "activity_category", nullable = false, length = 30)
    private String activityCategory;

    @Column(name = "activity_subcategory", length = 50)
    private String activitySubcategory;

    @Column(name = "entity_type", length = 50)
    private String entityType;

    @Column(name = "default_risk_score")
    private Integer defaultRiskScore;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "is_guest_accessible")
    private Boolean isGuestAccessible;

    @Column(name = "requires_authentication")
    private Boolean requiresAuthentication;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;
}
