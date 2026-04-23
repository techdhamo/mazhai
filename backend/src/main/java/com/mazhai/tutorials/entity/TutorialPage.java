package com.mazhai.tutorials.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tutorial_pages")
@Data
public class TutorialPage {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tutorial_id", nullable = false)
    private Tutorial tutorial;
    
    @Column(nullable = false)
    private Integer pageNumber;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Column(columnDefinition = "TEXT")
    private String htmlContent;
    
    @Column(columnDefinition = "TEXT")
    private String markdownContent;
    
    @Column(nullable = false)
    private String contentType; // TEXT, CODE, IMAGE, VIDEO, INTERACTIVE
    
    @Column(columnDefinition = "TEXT")
    private String metadata; // JSON metadata for additional info
    
    @Column(nullable = false)
    private Boolean isPublished = false;
    
    @Column(nullable = false)
    private Integer estimatedReadTime; // in minutes
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
