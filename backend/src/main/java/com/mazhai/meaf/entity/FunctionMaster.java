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
 * Level 7: Function Master (e.g., execute_hash, copy_output)
 */
@Entity
@Table(name = "function_master", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"feature_id", "slug"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FunctionMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "function_id")
    private UUID functionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feature_id", nullable = false)
    private FeatureMaster feature;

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
