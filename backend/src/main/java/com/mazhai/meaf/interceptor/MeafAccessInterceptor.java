package com.mazhai.meaf.interceptor;

import com.mazhai.meaf.service.MeafGovernanceService;
import com.mazhai.meaf.service.SEMService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * MEAF Access Control Interceptor for entire Mazhai ecosystem
 * Enforces entitlement-based access control across all services
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MeafAccessInterceptor implements HandlerInterceptor {

    private final MeafGovernanceService meafGovernanceService;
    private final SEMService semService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        String method = request.getMethod();
        
        log.debug("MEAF interceptor checking access to: {} {}", method, path);

        // Extract user info from token
        String userId = extractUserIdFromRequest(request);
        if (userId == null) {
            log.warn("Unauthorized access attempt to: {} {}", method, path);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        // Determine product and feature from path
        String productSlug = extractProductFromPath(path);
        String featureSlug = extractFeatureFromPath(path, method);

        // Check MEAF entitlement
        boolean hasAccess = meafGovernanceService.hasAccess(userId, productSlug, featureSlug);
        
        // Audit the access attempt
        meafGovernanceService.auditAccess(userId, productSlug, featureSlug, hasAccess);

        if (!hasAccess) {
            log.warn("Access denied for user: {} to product: {} feature: {}", userId, productSlug, featureSlug);
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }

        // Add MEAF headers
        response.addHeader("X-MEAF-User", userId);
        response.addHeader("X-MEAF-Product", productSlug);
        response.addHeader("X-MEAF-Feature", featureSlug);

        log.debug("Access granted for user: {} to product: {} feature: {}", userId, productSlug, featureSlug);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        if (ex != null) {
            String userId = extractUserIdFromRequest(request);
            String path = request.getRequestURI();
            log.error("MEAF interceptor error for user: {} on path: {}", userId, path, ex);
        }
    }

    private String extractUserIdFromRequest(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                // Validate token and extract user ID
                return semService.validateToken(token);
            }
        } catch (Exception e) {
            log.debug("Failed to extract user from request", e);
        }
        return null;
    }

    private String extractProductFromPath(String path) {
        // Map paths to products
        if (path.contains("/tools/")) {
            if (path.contains("hash-generator")) return "hash-generator";
            if (path.contains("jwt-decoder")) return "jwt-decoder";
            if (path.contains("json-formatter")) return "json-formatter";
            if (path.contains("base64-encoder")) return "base64-encoder";
            if (path.contains("uuid-generator")) return "uuid-generator";
            if (path.contains("regex-tester")) return "regex-tester";
            if (path.contains("url-encoder")) return "url-encoder";
            if (path.contains("rsa-keygen")) return "rsa-keygen";
            if (path.contains("ai-tutorial-generator")) return "ai-tutorial-generator";
        }
        
        if (path.contains("/tutorials/")) {
            if (path.contains("/tutorial-creator/")) return "tutorial-creator";
            if (path.contains("/generate")) return "tutorial-generator";
            return "tutorial-viewer";
        }
        
        if (path.contains("/ai/")) {
            if (path.contains("code-explainer")) return "ai-code-explainer";
            if (path.contains("sql-generator")) return "ai-sql-generator";
            return "ai-tutorial-generator";
        }
        
        // Default to general access
        return "general";
    }

    private String extractFeatureFromPath(String path, String method) {
        // Map paths and methods to features
        if (method.equals("GET")) {
            if (path.contains("/page")) return "read";
            if (path.contains("/list")) return "list";
            if (path.contains("/search")) return "search";
            return "view";
        }
        
        if (method.equals("POST")) {
            if (path.contains("/generate")) return "generate";
            if (path.contains("/create")) return "create";
            if (path.contains("/crawl")) return "crawl";
            if (path.contains("/bookmark")) return "bookmark";
            if (path.contains("/like")) return "like";
            return "create";
        }
        
        if (method.equals("PUT") || method.equals("PATCH")) {
            return "update";
        }
        
        if (method.equals("DELETE")) {
            return "delete";
        }
        
        return "access";
    }
}
