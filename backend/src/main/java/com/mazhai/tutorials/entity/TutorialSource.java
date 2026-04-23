package com.mazhai.tutorials.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tutorial_sources")
@Data
public class TutorialSource {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tutorial_id", nullable = false)
    private Tutorial tutorial;
    
    @Column(nullable = false)
    private String sourceName;
    
    @Column(nullable = false)
    private String sourceUrl;
    
    @Column(columnDefinition = "TEXT")
    private String sourceDescription;
    
    @Column(nullable = false)
    private String sourceType; // OFFICIAL_DOCUMENTATION, COMMUNITY_FORUM, BLOG, VIDEO_COURSE, BOOK
    
    @Column(nullable = false)
    private String credibility; // HIGH, MEDIUM, LOW
    
    @Column(columnDefinition = "TEXT")
    private String extractedContent;
    
    @Column(nullable = false)
    private Boolean isVerified = false;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
