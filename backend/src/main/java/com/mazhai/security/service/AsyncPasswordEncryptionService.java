package com.mazhai.security.service;

import com.mazhai.meaf.entity.UserSecret;
import com.mazhai.meaf.repository.UserSecretRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Async Password Encryption Service
 * Handles password encryption in background to avoid blocking user registration
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AsyncPasswordEncryptionService {

    private final UserSecretRepository userSecretRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordAuditService passwordAuditService;

    /**
     * Encrypt password asynchronously after user registration
     */
    @Async("passwordEncryptionExecutor")
    @Transactional
    public CompletableFuture<UserSecret> encryptPasswordAsync(
            UUID userId, 
            String plainPassword, 
            String ipAddress, 
            String userAgent) {
        
        log.info("Starting async password encryption for user: {}", userId);
        
        try {
            // Find or create user secret
            UserSecret userSecret = userSecretRepository.findByUserUserId(userId)
                    .orElseGet(() -> createNewUserSecret(userId));
            
            // Update encryption status
            userSecret.setEncryptionStatus("PROCESSING");
            userSecret.setUpdated_at(ZonedDateTime.now());
            userSecretRepository.save(userSecret);
            
            // Generate BCrypt hash with strength 10
            String hashedPassword = passwordEncoder.encode(plainPassword);
            
            // Update user secret with encrypted credentials
            userSecret.setCredentialHash(hashedPassword);
            userSecret.setCredentialAlgorithm("BCRYPT");
            userSecret.setCredentialStrength(10);
            userSecret.setCredentialModifiedAt(ZonedDateTime.now());
            userSecret.setCredentialModifiedBy("system_registration");
            userSecret.setCredentialChangeReason("Initial password setup during registration");
            userSecret.setIsEncrypted(true);
            userSecret.setEncryptionStatus("COMPLETED");
            userSecret.setUpdated_at(ZonedDateTime.now());
            
            // Save encrypted credentials
            UserSecret savedSecret = userSecretRepository.save(userSecret);
            
            // Log successful encryption
            passwordAuditService.logPasswordEncryption(
                userId, 
                "SUCCESS", 
                "Password encrypted successfully during registration",
                ipAddress,
                userAgent
            );
            
            log.info("Password encryption completed successfully for user: {}", userId);
            return CompletableFuture.completedFuture(savedSecret);
            
        } catch (Exception e) {
            log.error("Failed to encrypt password for user: {}", userId, e);
            
            // Mark encryption as failed
            UserSecret userSecret = userSecretRepository.findByUserUserId(userId)
                    .orElseGet(() -> createNewUserSecret(userId));
            userSecret.setEncryptionStatus("FAILED");
            userSecret.setUpdated_at(ZonedDateTime.now());
            userSecretRepository.save(userSecret);
            
            // Log encryption failure
            passwordAuditService.logPasswordEncryption(
                userId, 
                "FAILED", 
                "Password encryption failed: " + e.getMessage(),
                ipAddress,
                userAgent
            );
            
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Create new user secret record
     */
    private UserSecret createNewUserSecret(UUID userId) {
        UserSecret userSecret = new UserSecret();
        userSecret.setSecretId(UUID.randomUUID());
        userSecret.setEncryptionStatus("PENDING");
        userSecret.setIsEncrypted(false);
        userSecret.setFailedLoginAttempts(0);
        userSecret.setCreatedAt(ZonedDateTime.now());
        userSecret.setUpdatedAt(ZonedDateTime.now());
        return userSecret;
    }

    /**
     * Check if password encryption is completed
     */
    public boolean isPasswordEncryptionCompleted(UUID userId) {
        return userSecretRepository.findByUserUserId(userId)
                .map(secret -> "COMPLETED".equals(secret.getEncryptionStatus()))
                .orElse(false);
    }

    /**
     * Get encryption status for user
     */
    public String getEncryptionStatus(UUID userId) {
        return userSecretRepository.findByUserUserId(userId)
                .map(UserSecret::getEncryptionStatus)
                .orElse("NOT_FOUND");
    }

    /**
     * Retry failed password encryption
     */
    @Async("passwordEncryptionExecutor")
    @Transactional
    public CompletableFuture<UserSecret> retryPasswordEncryption(
            UUID userId, 
            String plainPassword, 
            String ipAddress, 
            String userAgent) {
        
        log.info("Retrying password encryption for user: {}", userId);
        
        UserSecret userSecret = userSecretRepository.findByUserUserId(userId)
                .orElseThrow(() -> new RuntimeException("User secret not found"));
        
        userSecret.setEncryptionStatus("RETRYING");
        userSecretRepository.save(userSecret);
        
        return encryptPasswordAsync(userId, plainPassword, ipAddress, userAgent);
    }
}
