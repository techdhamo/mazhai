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
 * Content Interaction - Unified interaction system for all content types
 * Supports comments, likes, shares, and other interactions with Web3 approach
 */
@Entity
@Table(name = "content_interaction", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"content_id", "user_id", "interaction_type"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentInteraction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "interaction_id")
    private String interactionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "content_id", nullable = false)
    private ContentBase content;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "interaction_type", nullable = false, length = 20)
    private String interactionType; // LIKE, COMMENT, SHARE, BOOKMARK, FOLLOW

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    public String getInteractionType() {
        return interactionType;
    }

    public void setInteractionType(String interactionType) {
        this.interactionType = interactionType;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Column(name = "interaction_content", columnDefinition = "TEXT")
    private String interactionContent; // For comments and other text-based interactions

    @Column(name = "parent_interaction_id")
    private String parentInteractionId; // For nested comments

    @Column(name = "interaction_data", columnDefinition = "JSON")
    private String interactionData; // Additional data for different interaction types

    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = true;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_web3", nullable = false)
    private Boolean isWeb3 = true;

    @Column(name = "sync_status", nullable = false, length = 20)
    private String syncStatus; // SYNCED, PENDING, FAILED, OFFLINE

    @Column(name = "offline_queue_id")
    private String offlineQueueId;

    @Column(name = "blockchain_hash", length = 100)
    private String blockchainHash;

    @Column(name = "interaction_hash", length = 100)
    private String interactionHash;

    @Column(name = "platform", length = 50)
    private String platform; // INTERNAL, TWITTER, FACEBOOK, etc.

    @Column(name = "share_url", length = 500)
    private String shareUrl; // For share interactions

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;
}
