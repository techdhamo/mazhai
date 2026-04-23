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
 * Active Activities - Active activity tracking
 */
@Entity
@Table(name = "active_activities", indexes = {
    @Index(name = "idx_active_activities_user_id", columnList = "user_id"),
    @Index(name = "idx_active_activities_activity_id", columnList = "activity_id"),
    @Index(name = "idx_active_activities_timestamp", columnList = "started_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActiveActivities {

    @Id
    @Column(name = "active_id", columnDefinition = "UUID")
    private String activeId;

    @Column(name = "user_id", columnDefinition = "UUID")
    private String userId;

    @Column(name = "activity_id", nullable = false, columnDefinition = "UUID")
    private String activityId;

    @Column(name = "session_id", length = 255)
    private String sessionId;

    @Column(name = "started_at")
    @CreationTimestamp
    private ZonedDateTime startedAt;

    @Column(name = "last_activity")
    @UpdateTimestamp
    private ZonedDateTime lastActivity;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
