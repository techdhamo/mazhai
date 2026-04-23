package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;

/**
 * Content Interaction - Content interaction tracking
 */
@Entity
@Table(name = "content_interaction", indexes = {
    @Index(name = "idx_content_interaction_content_id", columnList = "content_id"),
    @Index(name = "idx_content_interaction_user_id", columnList = "user_id"),
    @Index(name = "idx_content_interaction_type", columnList = "interaction_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentInteraction {

    @Id
    @Column(name = "interaction_id", columnDefinition = "UUID")
    private String interactionId;

    @Column(name = "content_id", nullable = false, columnDefinition = "UUID")
    private String contentId;

    @Column(name = "user_id", columnDefinition = "UUID")
    private String userId;

    @Column(name = "interaction_type", nullable = false, length = 50)
    private String interactionType;

    @Column(name = "session_id", length = 255)
    private String sessionId;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "created_at", nullable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;
}
