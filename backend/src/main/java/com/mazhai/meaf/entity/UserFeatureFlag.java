package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;

/**
 * User Feature Flag Assignments
 */
@Entity
@Table(name = "user_feature_flag", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "flag_id"}),
    indexes = {
        @Index(name = "idx_user_feature_flag_user_id", columnList = "user_id"),
        @Index(name = "idx_user_feature_flag_flag_id", columnList = "flag_id")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserFeatureFlag {

    @Id
    @Column(name = "assignment_id", columnDefinition = "UUID")
    private String assignmentId;

    @Column(name = "user_id", nullable = false, columnDefinition = "UUID")
    private String userId;

    @Column(name = "flag_id", nullable = false, columnDefinition = "UUID")
    private String flagId;

    @Column(name = "is_enabled", nullable = false)
    private Boolean isEnabled;

    @Column(name = "assigned_at", nullable = false)
    @CreationTimestamp
    private ZonedDateTime assignedAt;
}
