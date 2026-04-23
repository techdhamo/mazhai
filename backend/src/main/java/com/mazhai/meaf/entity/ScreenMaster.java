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
 * Level 4: Screen Master (e.g., Dashboard, Tool Workspace)
 */
@Entity
@Table(name = "screen_master", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"subproduct_id", "slug"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScreenMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "screen_id")
    private UUID screenId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subproduct_id", nullable = false)
    private SubproductMaster subproduct;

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
