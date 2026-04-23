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
 * User Secret - Secure storage for password hashes and security tracking
 * Separated from user_master for enhanced security and async processing
 */
@Entity
@Table(name = "user_secret")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSecret {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "secret_id")
    private UUID secretId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private UserMaster user;

    @Column(name = "credential_hash", nullable = false, length = 255)
    private String credentialHash;

    @Column(name = "credential_algorithm", nullable = false, length = 50)
    private String credentialAlgorithm = "BCRYPT";

    @Column(name = "credential_strength", nullable = false)
    private Integer credentialStrength = 10;

    @Column(name = "credential_salt", length = 100)
    private String credentialSalt;

    @Column(name = "credential_modified_at")
    private ZonedDateTime credentialModifiedAt;

    @Column(name = "credential_modified_by", length = 255)
    private String credentialModifiedBy;

    @Column(name = "credential_change_reason", length = 500)
    private String credentialChangeReason;

    @Column(name = "last_successful_login")
    private ZonedDateTime lastSuccessfulLogin;

    @Column(name = "last_login_ip", length = 45)
    private String lastLoginIp;

    @Column(name = "last_login_user_agent", columnDefinition = "TEXT")
    private String lastLoginUserAgent;

    @Column(name = "failed_login_attempts")
    private Integer failedLoginAttempts = 0;

    @Column(name = "account_locked_until")
    private ZonedDateTime accountLockedUntil;

    @Column(name = "security_flags", columnDefinition = "TEXT")
    private String securityFlags;

    @Column(name = "is_encrypted", nullable = false)
    private Boolean isEncrypted = false;

    @Column(name = "encryption_status", length = 50)
    private String encryptionStatus = "PENDING";

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    /**
     * Check if account is currently locked
     */
    public boolean isAccountLocked() {
        return accountLockedUntil != null && accountLockedUntil.isAfter(ZonedDateTime.now());
    }

    /**
     * Check if credential is properly encrypted
     */
    public boolean isCredentialSecure() {
        return isEncrypted && "COMPLETED".equals(encryptionStatus) && credentialHash != null;
    }

    /**
     * Get remaining lock duration in seconds
     */
    public Long getRemainingLockDuration() {
        if (!isAccountLocked()) {
            return 0L;
        }
        return accountLockedUntil.toEpochSecond() - ZonedDateTime.now().toEpochSecond();
    }
}
