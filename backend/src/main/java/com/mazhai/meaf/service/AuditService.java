package com.mazhai.meaf.service;

import com.mazhai.meaf.entity.AuditMaster;
import com.mazhai.meaf.entity.UserMaster;
import com.mazhai.meaf.repository.AuditRepository;
import com.mazhai.meaf.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

/**
 * Audit Logging Service
 * Tracks all entitlement checks and actions
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditRepository auditRepository;
    private final UserRepository userRepository;

    /**
     * Log entitlement check (async for performance)
     */
    @Async
    public void logEntitlementCheck(
        UUID userId,
        String entitlementPath,
        String actionType,
        String result,
        String clientIp,
        String userAgent,
        Map<String, Object> metadata
    ) {
        try {
            UserMaster user = userId != null ? userRepository.findById(userId).orElse(null) : null;

            AuditMaster audit = AuditMaster.builder()
                .user(user)
                .entitlementPath(entitlementPath)
                .actionType(actionType)
                .result(result)
                .clientIp(clientIp)
                .userAgent(userAgent)
                .metadata(metadata)
                .build();

            auditRepository.save(audit);
            log.debug("Audit logged: {} | {} | {} | {}", userId, actionType, entitlementPath, result);
        } catch (Exception e) {
            log.error("Failed to log audit: {}", e.getMessage(), e);
        }
    }
}
