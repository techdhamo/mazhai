package com.mazhai.content.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.ZonedDateTime;

/**
 * Offline Queue - Web3 offline-first operation queue
 * Holds operations until connection is restored
 */
@Entity
@Table(name = "offline_queue")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfflineQueue {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "queue_id")
    private String queueId;

    public String getQueueId() {
        return queueId;
    }

    public void setQueueId(String queueId) {
        this.queueId = queueId;
    }

    @Column(name = "operation_type", nullable = false, length = 50)
    private String operationType; // CREATE, UPDATE, DELETE, INTERACTION, MESSAGE

    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType; // CONTENT, INTERACTION, CHAT, USER, AUDIT

    @Column(name = "entity_id")
    private String entityId; // Reference to the main entity

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "operation_data", columnDefinition = "JSON")
    private String operationData; // Complete operation data

    @Column(name = "priority", nullable = false)
    private Integer priority = 5; // 1-10, 1 being highest

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "max_retries", nullable = false)
    private Integer maxRetries = 3;

    @Column(name = "status", nullable = false, length = 20)
    private String status; // PENDING, PROCESSING, COMPLETED, FAILED, CANCELLED

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "next_retry_at")
    private ZonedDateTime nextRetryAt;

    @Column(name = "expires_at")
    private ZonedDateTime expiresAt;

    @Column(name = "is_critical", nullable = false)
    private Boolean isCritical = false;

    @Column(name = "requires_internet", nullable = false)
    private Boolean requiresInternet = true;

    @Column(name = "blockchain_operation", nullable = false)
    private Boolean isBlockchainOperation = false;

    @Column(name = "dependencies", columnDefinition = "JSON")
    private String dependencies; // Array of dependent operation IDs

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    @Column(name = "processed_at")
    private ZonedDateTime processedAt;
}
