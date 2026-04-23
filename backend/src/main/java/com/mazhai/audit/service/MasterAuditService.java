package com.mazhai.audit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mazhai.meaf.entity.AuditMaster;
import com.mazhai.meaf.repository.AuditRepository;
import com.mazhai.meaf.repository.ActivityMasterRepository;
import com.mazhai.meaf.entity.ActivityMaster;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Master Audit Service for Comprehensive Activity Logging
 * Tracks all user activities: guest visits, logins, registrations, tool usage, content interactions
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MasterAuditService {

    private final AuditRepository auditRepository;
    private final ObjectMapper objectMapper;
    private final ActivityMasterRepository activityMasterRepository;

    /**
     * Log guest visit
     */
    @Async("securityAuditExecutor")
    public void logGuestVisit(HttpServletRequest request, String sessionId) {
        try {
            // Get activity description from ActivityMaster
            String description = activityMasterRepository.getDescriptionByActivityId("GUEST_VISIT")
                    .orElse("Guest user visited the application");
            
            AuditMaster audit = AuditMaster.builder()
                    .sessionId(sessionId)
                    .activityType("GUEST_VISIT")
                    .activityCategory("AUTH")
                    .action("VISIT")
                    .description(description)
                    .result("SUCCESS")
                    .ipAddress(getClientIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .referrer(request.getHeader("Referer"))
                    .durationMs(0)
                    .riskScore(0)
                    .build();

            auditRepository.save(audit);
            log.debug("Logged guest visit for session: {}", sessionId);
        } catch (Exception e) {
            log.error("Failed to log guest visit", e);
        }
    }

    /**
     * Log user authentication activity
     */
    @Async("securityAuditExecutor")
    public void logAuthActivity(UUID userId, String activityType, String action, String result, 
                              String description, HttpServletRequest request, long durationMs) {
        try {
            Map<String, Object> primaryAttributes = new HashMap<>();
            primaryAttributes.put("auth_method", "standard");
            primaryAttributes.put("timestamp", LocalDateTime.now());

            AuditMaster audit = AuditMaster.builder()
                    .userId(userId)
                    .activityType(activityType)
                    .activityCategory("AUTH")
                    .action(action)
                    .description(description)
                    .result(result)
                    .ipAddress(getClientIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .deviceFingerprint(request.getHeader("X-Device-Fingerprint"))
                    .durationMs((int) durationMs)
                    .primaryAttributes(objectMapper.writeValueAsString(primaryAttributes))
                    .riskScore(calculateAuthRiskScore(activityType, result))
                    .build();

            auditRepository.save(audit);
            log.debug("Logged auth activity: {} for user: {}", activityType, userId);
        } catch (Exception e) {
            log.error("Failed to log auth activity", e);
        }
    }

    /**
     * Log tool usage
     */
    @Async("securityAuditExecutor")
    public void logToolUsage(UUID userId, String toolId, String toolName, String action, 
                           Map<String, Object> toolAttributes, HttpServletRequest request, long durationMs) {
        try {
            Map<String, Object> primaryAttributes = new HashMap<>();
            primaryAttributes.put("tool_id", toolId);
            primaryAttributes.put("tool_name", toolName);
            primaryAttributes.put("action", action);
            if (toolAttributes != null) {
                primaryAttributes.putAll(toolAttributes);
            }

            AuditMaster audit = AuditMaster.builder()
                    .userId(userId)
                    .activityType("TOOL_USAGE")
                    .activityCategory("TOOLS")
                    .entityType("TOOL")
                    .entityId(toolId)
                    .entityName(toolName)
                    .action(action)
                    .description(String.format("User used %s tool: %s", action, toolName))
                    .result("SUCCESS")
                    .ipAddress(getClientIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .durationMs((int) durationMs)
                    .primaryAttributes(objectMapper.writeValueAsString(primaryAttributes))
                    .riskScore(calculateToolRiskScore(toolId, action))
                    .build();

            auditRepository.save(audit);
            log.debug("Logged tool usage: {} for user: {}", toolName, userId);
        } catch (Exception e) {
            log.error("Failed to log tool usage", e);
        }
    }

    /**
     * Log content interaction
     */
    @Async("securityAuditExecutor")
    public void logContentInteraction(UUID userId, String contentId, String contentType, 
                                    String action, String title, HttpServletRequest request) {
        try {
            Map<String, Object> primaryAttributes = new HashMap<>();
            primaryAttributes.put("content_id", contentId);
            primaryAttributes.put("content_type", contentType);
            primaryAttributes.put("action", action);
            primaryAttributes.put("title", title);

            AuditMaster audit = AuditMaster.builder()
                    .userId(userId)
                    .activityType("CONTENT_" + action.toUpperCase())
                    .activityCategory("CONTENT")
                    .entityType(contentType.toUpperCase())
                    .entityId(contentId)
                    .entityName(title)
                    .action(action)
                    .description(String.format("User %s %s: %s", action.toLowerCase(), contentType.toLowerCase(), title))
                    .result("SUCCESS")
                    .ipAddress(getClientIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .durationMs(0)
                    .primaryAttributes(objectMapper.writeValueAsString(primaryAttributes))
                    .riskScore(calculateContentRiskScore(action))
                    .build();

            auditRepository.save(audit);
            log.debug("Logged content interaction: {} {} for user: {}", action, contentType, userId);
        } catch (Exception e) {
            log.error("Failed to log content interaction", e);
        }
    }

    /**
     * Log tutorial progress
     */
    @Async("securityAuditExecutor")
    public void logTutorialProgress(UUID userId, String tutorialId, String tutorialTitle, 
                                  String progress, HttpServletRequest request) {
        try {
            Map<String, Object> primaryAttributes = new HashMap<>();
            primaryAttributes.put("tutorial_id", tutorialId);
            primaryAttributes.put("tutorial_title", tutorialTitle);
            primaryAttributes.put("progress", progress);

            AuditMaster audit = AuditMaster.builder()
                    .userId(userId)
                    .activityType("TUTORIAL_PROGRESS")
                    .activityCategory("TUTORIALS")
                    .entityType("TUTORIAL")
                    .entityId(tutorialId)
                    .entityName(tutorialTitle)
                    .action("PROGRESS")
                    .description(String.format("User tutorial progress: %s - %s", tutorialTitle, progress))
                    .result("SUCCESS")
                    .ipAddress(getClientIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .durationMs(0)
                    .primaryAttributes(objectMapper.writeValueAsString(primaryAttributes))
                    .riskScore(0)
                    .build();

            auditRepository.save(audit);
            log.debug("Logged tutorial progress: {} for user: {}", tutorialTitle, userId);
        } catch (Exception e) {
            log.error("Failed to log tutorial progress", e);
        }
    }

    /**
     * Log system events
     */
    @Async("securityAuditExecutor")
    @Transactional
    public void logSystemEvent(String activityType, String action, String description, 
                             String result, Map<String, Object> attributes) {
        try {
            AuditMaster audit = AuditMaster.builder()
                    .activityType(activityType)
                    .activityCategory("SYSTEM")
                    .action(action)
                    .description(description)
                    .result(result)
                    .durationMs(0)
                    .primaryAttributes(objectMapper.writeValueAsString(attributes))
                    .riskScore(calculateSystemRiskScore(activityType, result))
                    .serverInstance(getServerInstance())
                    .build();

            auditRepository.save(audit);
            log.debug("Logged system event: {} - {}", activityType, action);
        } catch (Exception e) {
            log.error("Failed to log system event", e);
        }
    }

    /**
     * Log security events
     */
    @Async("securityAuditExecutor")
    public void logSecurityEvent(UUID userId, String eventType, String description, 
                               String ipAddress, String userAgent, int riskScore) {
        try {
            Map<String, Object> primaryAttributes = new HashMap<>();
            primaryAttributes.put("security_event_type", eventType);
            primaryAttributes.put("risk_assessment", riskScore);

            AuditMaster audit = AuditMaster.builder()
                    .userId(userId)
                    .activityType("SECURITY_EVENT")
                    .activityCategory("SECURITY")
                    .action(eventType)
                    .description(description)
                    .result("DETECTED")
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .durationMs(0)
                    .primaryAttributes(objectMapper.writeValueAsString(primaryAttributes))
                    .riskScore(riskScore)
                    .serverInstance(getServerInstance())
                    .build();

            auditRepository.save(audit);
            log.warn("Logged security event: {} for user: {} with risk: {}", eventType, userId, riskScore);
        } catch (Exception e) {
            log.error("Failed to log security event", e);
        }
    }

    /**
     * Log error events
     */
    @Async("securityAuditExecutor")
    public void logErrorEvent(UUID userId, String errorType, String errorMessage, 
                            String stackTrace, HttpServletRequest request) {
        try {
            Map<String, Object> primaryAttributes = new HashMap<>();
            primaryAttributes.put("error_type", errorType);
            primaryAttributes.put("error_message", errorMessage);
            if (stackTrace != null && stackTrace.length() > 1000) {
                primaryAttributes.put("stack_trace", stackTrace.substring(0, 1000) + "...");
            } else {
                primaryAttributes.put("stack_trace", stackTrace);
            }

            AuditMaster audit = AuditMaster.builder()
                    .userId(userId)
                    .activityType("ERROR_EVENT")
                    .activityCategory("SYSTEM")
                    .action(errorType)
                    .description("System error occurred: " + errorMessage)
                    .result("ERROR")
                    .ipAddress(getClientIpAddress(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .durationMs(0)
                    .primaryAttributes(objectMapper.writeValueAsString(primaryAttributes))
                    .riskScore(50) // Medium risk for errors
                    .serverInstance(getServerInstance())
                    .build();

            auditRepository.save(audit);
            log.error("Logged error event: {} for user: {}", errorType, userId);
        } catch (Exception e) {
            log.error("Failed to log error event", e);
        }
    }

    /**
     * Get client IP address from request
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }

    /**
     * Calculate risk score for authentication events
     */
    private int calculateAuthRiskScore(String activityType, String result) {
        int baseScore = 0;
        
        if ("FAILURE".equals(result)) {
            baseScore += 20;
        }
        
        if ("LOGIN".equals(activityType)) {
            baseScore += 10;
        } else if ("REGISTER".equals(activityType)) {
            baseScore += 5;
        }
        
        return Math.min(baseScore, 100);
    }

    /**
     * Calculate risk score for tool usage
     */
    private int calculateToolRiskScore(String toolId, String action) {
        // Base risk score for tool usage
        int baseScore = 5;
        
        // Higher risk for certain actions
        if ("DELETE".equals(action) || "RESET".equals(action)) {
            baseScore += 15;
        } else if ("EXPORT".equals(action) || "DOWNLOAD".equals(action)) {
            baseScore += 10;
        }
        
        return Math.min(baseScore, 100);
    }

    /**
     * Calculate risk score for content interactions
     */
    private int calculateContentRiskScore(String action) {
        return switch (action) {
            case "DELETE" -> 30;
            case "EDIT" -> 10;
            case "CREATE" -> 5;
            default -> 0;
        };
    }

    /**
     * Calculate risk score for system events
     */
    private int calculateSystemRiskScore(String activityType, String result) {
        return switch (activityType) {
            case "SECURITY_EVENT" -> 70;
            case "ERROR_EVENT" -> 50;
            case "SYSTEM_EVENT" -> 20;
            default -> 0;
        };
    }

    /**
     * Get server instance identifier
     */
    private String getServerInstance() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown";
        }
    }
}
