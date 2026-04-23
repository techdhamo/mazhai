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
 * Level 3: Sub-Product Master (e.g., SHA256, Bcrypt, MD5)
 */
@Entity
@Table(name = "subproduct_master", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"product_id", "slug"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubproductMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "subproduct_id")
    private UUID subproductId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductMaster product;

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
