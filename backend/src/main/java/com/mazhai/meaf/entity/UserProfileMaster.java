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
 * User Profile Master - Enhanced user profiling for authorization
 */
@Entity
@Table(name = "user_profile_master", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "profile_type"}),
    indexes = {
        @Index(name = "idx_user_profile_master_user_id", columnList = "user_id"),
        @Index(name = "idx_user_profile_master_type", columnList = "profile_type")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileMaster {

    @Id
    @Column(name = "profile_id", columnDefinition = "UUID")
    private String profileId;

    @Column(name = "user_id", nullable = false, columnDefinition = "UUID")
    private String userId;

    @Column(name = "profile_name", nullable = false, length = 100)
    private String profileName;

    @Column(name = "profile_type", nullable = false, length = 30)
    private String profileType;

    @Column(name = "profile_data", nullable = false, columnDefinition = "JSONB")
    private String profileData;

    @Column(name = "confidence_score")
    private Double confidenceScore;

    @Column(name = "last_updated")
    @UpdateTimestamp
    private ZonedDateTime lastUpdated;

    @Column(name = "expires_at")
    private ZonedDateTime expiresAt;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
