package com.mazhai.content.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.ZonedDateTime;

/**
 * Author Reader - Manages author-reader relationships with availability-based population
 * User-specific information stored based on availability
 */
@Entity
@Table(name = "author_reader", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"author_id", "reader_id"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthorReader {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "author_reader_id")
    private String authorReaderId;

    @Column(name = "author_id", nullable = false)
    private String authorId;

    @Column(name = "reader_id", nullable = false)
    private String readerId;

    @Column(name = "relationship_type", nullable = false, length = 20)
    private String relationshipType; // FOLLOWER, SUBSCRIBER, MENTOR, STUDENT

    @Column(name = "status", nullable = false, length = 20)
    private String status; // ACTIVE, INACTIVE, BLOCKED, PENDING

    @Column(name = "subscription_level")
    private String subscriptionLevel; // FREE, PREMIUM, EXCLUSIVE

    @Column(name = "preferences", columnDefinition = "JSON")
    private String preferences; // Reader preferences for author content

    @Column(name = "notification_settings", columnDefinition = "JSON")
    private String notificationSettings; // Notification preferences

    @Column(name = "reading_history", columnDefinition = "JSON")
    private String readingHistory; // Track of read content

    @Column(name = "engagement_score")
    private Double engagementScore; // Calculate based on interactions

    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = true;

    @Column(name = "availability_status", length = 20)
    private String availabilityStatus; // ONLINE, OFFLINE, BUSY, AWAY

    @Column(name = "last_interaction_at")
    private ZonedDateTime lastInteractionAt;

    @Column(name = "interaction_frequency")
    private String interactionFrequency; // DAILY, WEEKLY, MONTHLY, RARELY

    @Column(name = "content_preferences", columnDefinition = "JSON")
    private String contentPreferences; // Preferred content types and topics

    @Column(name = "privacy_settings", columnDefinition = "JSON")
    private String privacySettings; // Privacy controls for data sharing

    @Column(name = "is_web3", nullable = false)
    private Boolean isWeb3 = true;

    @Column(name = "sync_status", nullable = false, length = 20)
    private String syncStatus; // SYNCED, PENDING, FAILED, OFFLINE

    @Column(name = "offline_queue_id")
    private String offlineQueueId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    @Column(name = "followed_at")
    private ZonedDateTime followedAt;
}
