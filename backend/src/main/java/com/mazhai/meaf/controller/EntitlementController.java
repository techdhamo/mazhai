package com.mazhai.meaf.controller;

import com.mazhai.meaf.dto.SEMResponse;
import com.mazhai.meaf.service.AuditService;
import com.mazhai.meaf.service.SEMService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Entitlement API Controller
 * Provides SEM generation and access check endpoints
 */
@RestController
@RequestMapping("/meaf")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", allowCredentials = "false")
public class EntitlementController {

    private final SEMService semService;
    private final AuditService auditService;

    /**
     * Generate SEM for authenticated user
     * POST /api/meaf/generate-sem
     */
    @PostMapping("/generate-sem")
    public ResponseEntity<SEMResponse> generateSEM(
        @RequestAttribute("userId") UUID userId,
        HttpServletRequest request
    ) {
        log.info("Generating SEM for user: {}", userId);

        SEMResponse response = semService.generateSEM(userId);

        // Log audit
        auditService.logEntitlementCheck(
            userId,
            "meaf.generate-sem",
            "SEM_GENERATION",
            response.isSuccess() ? "SUCCESS" : "ERROR",
            request.getRemoteAddr(),
            request.getHeader("User-Agent"),
            Map.of("grantsCount", response.getGrantsCount() != null ? response.getGrantsCount() : 0)
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Check access to specific path
     * POST /api/meaf/check-access
     */
    @PostMapping("/check-access")
    public ResponseEntity<Map<String, Object>> checkAccess(
        @RequestAttribute("userId") UUID userId,
        @RequestAttribute("tierId") Integer tierId,
        @RequestBody Map<String, String> request,
        HttpServletRequest httpRequest
    ) {
        String path = request.get("path");
        log.debug("Checking access for user {} to path: {}", userId, path);

        boolean allowed = semService.checkAccess(userId, tierId, path);

        // Log audit
        auditService.logEntitlementCheck(
            userId,
            path,
            "ACCESS_CHECK",
            allowed ? "ACCESS_GRANTED" : "ACCESS_DENIED",
            httpRequest.getRemoteAddr(),
            httpRequest.getHeader("User-Agent"),
            Map.of("path", path)
        );

        Map<String, Object> response = new HashMap<>();
        response.put("allowed", allowed);
        response.put("path", path);

        return ResponseEntity.ok(response);
    }

    /**
     * Get attribute value
     * POST /api/meaf/get-attribute
     */
    @PostMapping("/get-attribute")
    public ResponseEntity<Map<String, Object>> getAttribute(
        @RequestAttribute("userId") UUID userId,
        @RequestAttribute("tierId") Integer tierId,
        @RequestBody Map<String, String> request,
        HttpServletRequest httpRequest
    ) {
        String attributePath = request.get("attributePath");
        log.debug("Getting attribute for user {} at path: {}", userId, attributePath);

        Map<String, Object> attributeValue = semService.getAttributeValue(userId, tierId, attributePath);

        // Log audit
        auditService.logEntitlementCheck(
            userId,
            attributePath,
            "ATTRIBUTE_READ",
            "SUCCESS",
            httpRequest.getRemoteAddr(),
            httpRequest.getHeader("User-Agent"),
            Map.of("attributePath", attributePath)
        );

        Map<String, Object> response = new HashMap<>();
        response.put("attributePath", attributePath);
        response.put("value", attributeValue);

        return ResponseEntity.ok(response);
    }
}
