package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Level 6: Feature Master (e.g., File Upload, History Sync)
 */
@Entity
@Table(name = "feature_master", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"layout_id", "slug"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeatureMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "feature_id")
    private UUID featureId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "layout_id", nullable = false)
    private LayoutMaster layout;

    @Column(name = "slug", nullable = false, length = 50)
    private String slug;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;
}
