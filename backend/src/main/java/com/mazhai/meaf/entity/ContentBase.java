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
 * Content Base - Content management
 */
@Entity
@Table(name = "content_base", indexes = {
    @Index(name = "idx_content_base_user_id", columnList = "user_id"),
    @Index(name = "idx_content_base_type", columnList = "content_type"),
    @Index(name = "idx_content_base_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentBase {

    @Id
    @Column(name = "content_id", columnDefinition = "UUID")
    private String contentId;

    @Column(name = "user_id", columnDefinition = "UUID")
    private String userId;

    @Column(name = "content_type", nullable = false, length = 50)
    private String contentType;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "slug", nullable = false, unique = true, length = 255)
    private String slug;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "excerpt", length = 500)
    private String excerpt;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "published_at")
    private ZonedDateTime publishedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
