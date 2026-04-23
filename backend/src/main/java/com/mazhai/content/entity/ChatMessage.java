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
 * Chat Message - Internal chat service for user interactions
 * Web3-first approach with offline capabilities
 */
@Entity
@Table(name = "chat_message")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "message_id")
    private String messageId;

    @Column(name = "chat_room_id", nullable = false)
    private String chatRoomId;

    @Column(name = "sender_id", nullable = false)
    private String senderId;

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getChatRoomId() {
        return chatRoomId;
    }

    public void setChatRoomId(String chatRoomId) {
        this.chatRoomId = chatRoomId;
    }

    public Boolean getIsWeb3() {
        return isWeb3;
    }

    public void setIsWeb3(Boolean isWeb3) {
        this.isWeb3 = isWeb3;
    }

    public String getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(String syncStatus) {
        this.syncStatus = syncStatus;
    }

    public String getMessageHash() {
        return messageHash;
    }

    public void setMessageHash(String messageHash) {
        this.messageHash = messageHash;
    }

    @Column(name = "receiver_id")
    private String receiverId; // For direct messages

    @Column(name = "message_type", nullable = false, length = 20)
    private String messageType; // TEXT, IMAGE, FILE, SYSTEM, CONTENT_SHARE

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "attachments", columnDefinition = "JSON")
    private String attachments; // JSON array of attachments

    @Column(name = "reply_to_message_id")
    private String replyToMessageId; // For threaded conversations

    @Column(name = "is_edited", nullable = false)
    private Boolean isEdited = false;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(ZonedDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;

    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = false;

    @Column(name = "is_web3", nullable = false)
    private Boolean isWeb3 = true;

    @Column(name = "sync_status", nullable = false, length = 20)
    private String syncStatus; // SYNCED, PENDING, FAILED, OFFLINE

    @Column(name = "offline_queue_id")
    private String offlineQueueId;

    @Column(name = "blockchain_hash", length = 100)
    private String blockchainHash;

    @Column(name = "message_hash", length = 100)
    private String messageHash;

    @Column(name = "room_type", nullable = false, length = 20)
    private String roomType; // DIRECT, GROUP, CONTENT, SUPPORT

    @Column(name = "metadata", columnDefinition = "JSON")
    private String metadata; // Additional message metadata

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    @Column(name = "read_at")
    private ZonedDateTime readAt;

    @Column(name = "edited_at")
    private ZonedDateTime editedAt;
}
