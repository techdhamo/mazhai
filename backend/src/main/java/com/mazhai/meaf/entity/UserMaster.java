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
 * User Master - User profiles with tier information
 */
@Entity
@Table(name = "user_master")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "email", unique = true, length = 255)
    private String email;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "current_tier_id", nullable = false)
    private TierMaster currentTier;

    @Column(name = "tier_expires_at")
    private ZonedDateTime tierExpiresAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    @Column(name = "email_consent", nullable = false)
    private Boolean emailConsent = false;

    @Column(name = "notification_consent", nullable = false)
    private Boolean notificationConsent = false;

    @Column(name = "unsubscribed_at")
    private ZonedDateTime unsubscribedAt;
}
