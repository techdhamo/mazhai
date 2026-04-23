package com.mazhai.content.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.ZonedDateTime;
import java.util.List;

/**
 * Content Base - Unified scaffold for all content types (Blogs, Tutorials, Tools, etc.)
 * Web3-first approach with offline-first capabilities
 */
@Entity
@Table(name = "content_base", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"slug"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentBase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "content_id")
    private String contentId;

    @Column(name = "slug", nullable = false, unique = true, length = 200)
    private String slug;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "content_type", nullable = false, length = 50)
    private String contentType; // BLOG, TUTORIAL, TOOL, DOCUMENT, etc.

    @Column(name = "status", nullable = false, length = 20)
    private String status; // DRAFT, PUBLISHED, ARCHIVED, DELETED

    @Column(name = "author_id", nullable = false)
    private String authorId;

    @Column(name = "excerpt", length = 1000)
    private String excerpt;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "featured_image", length = 500)
    private String featuredImage;

    @Column(name = "tags", length = 500)
    private String tags; // JSON array of tags

    @Column(name = "categories", length = 500)
    private String categories; // JSON array of categories

    @Column(name = "meta_data", columnDefinition = "JSON")
    private String metaData; // Additional metadata for different content types

    @Column(name = "view_count", nullable = false)
    private Long viewCount = 0L;

    @Column(name = "like_count", nullable = false)
    private Long likeCount = 0L;

    @Column(name = "comment_count", nullable = false)
    private Long commentCount = 0L;

    @Column(name = "share_count", nullable = false)
    private Long shareCount = 0L;

    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured = false;

    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = true;

    @Column(name = "is_web3", nullable = false)
    private Boolean isWeb3 = true; // Web3-first approach

    @Column(name = "sync_status", nullable = false, length = 20)
    private String syncStatus; // SYNCED, PENDING, FAILED, OFFLINE

    @Column(name = "offline_queue_id")
    private String offlineQueueId; // Reference to offline operation queue

    @Column(name = "blockchain_hash", length = 100)
    private String blockchainHash; // For Web3 content verification

    @Column(name = "content_hash", length = 100)
    private String contentHash; // For integrity verification

    @OneToMany(mappedBy = "content", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ContentInteraction> interactions;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    @Column(name = "published_at")
    private ZonedDateTime publishedAt;

    public ZonedDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(ZonedDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }
}
