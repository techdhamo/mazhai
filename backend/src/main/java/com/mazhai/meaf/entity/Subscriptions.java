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
 * Subscriptions - User subscription management
 */
@Entity
@Table(name = "subscriptions", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "subscription_type"}),
    indexes = {
        @Index(name = "idx_subscriptions_user_id", columnList = "user_id"),
        @Index(name = "idx_subscriptions_type", columnList = "subscription_type"),
        @Index(name = "idx_subscriptions_status", columnList = "status")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Subscriptions {

    @Id
    @Column(name = "subscription_id", columnDefinition = "UUID")
    private String subscriptionId;

    @Column(name = "user_id", nullable = false, columnDefinition = "UUID")
    private String userId;

    @Column(name = "subscription_type", nullable = false, length = 50)
    private String subscriptionType;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "plan_name", length = 100)
    private String planName;

    @Column(name = "price")
    private Double price;

    @Column(name = "currency", length = 3)
    private String currency;

    @Column(name = "billing_cycle", length = 20)
    private String billingCycle;

    @Column(name = "started_at")
    private ZonedDateTime startedAt;

    @Column(name = "ends_at")
    private ZonedDateTime endsAt;

    @Column(name = "auto_renew")
    private Boolean autoRenew;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
