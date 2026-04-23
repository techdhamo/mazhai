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
 * Level 5: Layout Master (e.g., Sidebar, Main Panel, Settings Modal)
 */
@Entity
@Table(name = "layout_master", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"screen_id", "slug"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LayoutMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "layout_id")
    private UUID layoutId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screen_id", nullable = false)
    private ScreenMaster screen;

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
