package com.mazhai.security.service;

import com.mazhai.meaf.entity.AuditMaster;
import com.mazhai.meaf.repository.AuditRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Password Audit Service
 * Tracks all password-related security events
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordAuditService {

    private final AuditRepository auditRepository;

    /**
     * Log password encryption events
     */
    @Transactional
    public void logPasswordEncryption(UUID userId, String status, String details, String ipAddress, String userAgent) {
        AuditMaster audit = createAuditEntry(userId, "PASSWORD_ENCRYPTION", status, details, ipAddress, userAgent);
        auditRepository.save(audit);
        log.info("Password encryption audit logged for user {}: {} - {}", userId, status, details);
    }

    /**
     * Log password change events
     */
    @Transactional
    public void logPasswordChange(UUID userId, String changedBy, String reason, String ipAddress, String userAgent) {
        String details = String.format("Password changed by %s. Reason: %s", changedBy, reason);
        AuditMaster audit = createAuditEntry(userId, "PASSWORD_CHANGE", "SUCCESS", details, ipAddress, userAgent);
        auditRepository.save(audit);
        log.info("Password change audit logged for user {}: {}", userId, details);
    }

    /**
     * Log login attempts
     */
    @Transactional
    public void logLoginAttempt(UUID userId, String status, String details, String ipAddress, String userAgent) {
        AuditMaster audit = createAuditEntry(userId, "LOGIN_ATTEMPT", status, details, ipAddress, userAgent);
        auditRepository.save(audit);
        log.info("Login attempt audit logged for user {}: {} - {}", userId, status, details);
    }

    /**
     * Log password reset events
     */
    @Transactional
    public void logPasswordReset(UUID userId, String resetMethod, String ipAddress, String userAgent) {
        String details = String.format("Password reset initiated via %s", resetMethod);
        AuditMaster audit = createAuditEntry(userId, "PASSWORD_RESET", "INITIATED", details, ipAddress, userAgent);
        auditRepository.save(audit);
        log.info("Password reset audit logged for user {}: {}", userId, details);
    }

    /**
     * Log security violations
     */
    @Transactional
    public void logSecurityViolation(UUID userId, String violationType, String details, String ipAddress, String userAgent) {
        AuditMaster audit = createAuditEntry(userId, "SECURITY_VIOLATION", "DETECTED", details, ipAddress, userAgent);
        auditRepository.save(audit);
        log.warn("Security violation audit logged for user {}: {} - {}", userId, violationType, details);
    }

    /**
     * Create standard audit entry
     */
    private AuditMaster createAuditEntry(UUID userId, String action, String status, String details, String ipAddress, String userAgent) {
        AuditMaster audit = new AuditMaster();
        audit.setAuditId(UUID.randomUUID());
        audit.setUserId(userId);
        audit.setAction(action);
        audit.setEntityType("USER_SECRET");
        audit.setEntityId(userId.toString());
        audit.setDetails(details);
        audit.setIpAddress(ipAddress);
        audit.setUserAgent(userAgent);
        audit.setCreatedAt(ZonedDateTime.now());
        return audit;
    }
}
