package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;

/**
 * Tier Master - GUEST, FREE, PRO
 */
@Entity
@Table(name = "tier_master")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TierMaster {

    @Id
    @Column(name = "tier_id")
    private Integer tierId;

    @Column(name = "tier_name", unique = true, nullable = false, length = 20)
    private String tierName;

    @Column(name = "display_name", nullable = false, length = 50)
    private String displayName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;
}
