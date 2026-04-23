package com.mazhai.audit.interceptor;

import com.mazhai.audit.service.MasterAuditService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.UUID;

/**
 * Audit Interceptor for HTTP Request Logging
 * Automatically logs all HTTP requests and responses
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditInterceptor implements HandlerInterceptor {

    private final MasterAuditService masterAuditService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Generate request ID for tracking
        String requestId = UUID.randomUUID().toString();
        request.setAttribute("requestId", requestId);
        request.setAttribute("requestStartTime", System.currentTimeMillis());
        
        // Log request start
        log.debug("Request started: {} {} - Request ID: {}", 
                request.getMethod(), request.getRequestURI(), requestId);
        
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, 
                               Object handler, Exception ex) {
        try {
            String requestId = (String) request.getAttribute("requestId");
            Long startTime = (Long) request.getAttribute("requestStartTime");
            long duration = startTime != null ? System.currentTimeMillis() - startTime : 0;

            // Log HTTP request completion
            logHttpRequest(request, response, requestId, duration, ex);
            
        } catch (Exception e) {
            log.error("Failed to audit HTTP request", e);
        }
    }

    private void logHttpRequest(HttpServletRequest request, HttpServletResponse response, 
                              String requestId, long duration, Exception ex) {
        try {
            String uri = request.getRequestURI();
            String method = request.getMethod();
            int statusCode = response.getStatus();
            
            // Determine if this is a guest visit (no authentication)
            String sessionId = getSessionId(request);
            
            // Log as guest visit for root path and basic pages
            if (isGuestVisit(uri, method)) {
                masterAuditService.logGuestVisit(request, sessionId);
            }
            
            // Log HTTP request details
            log.debug("Request completed: {} {} - Status: {} - Duration: {}ms - Request ID: {}", 
                    method, uri, statusCode, duration, requestId);
            
            // Log errors if any
            if (ex != null) {
                masterAuditService.logErrorEvent(null, "HTTP_EXCEPTION", 
                        ex.getMessage(), getStackTrace(ex), request);
            }
            
        } catch (Exception e) {
            log.error("Failed to log HTTP request audit", e);
        }
    }

    private String getSessionId(HttpServletRequest request) {
        // Try to get session ID from various sources
        String sessionId = request.getHeader("X-Session-ID");
        if (sessionId == null) {
            sessionId = request.getParameter("sessionId");
        }
        if (sessionId == null && request.getSession(false) != null) {
            sessionId = request.getSession().getId();
        }
        if (sessionId == null) {
            sessionId = UUID.randomUUID().toString(); // Generate temporary ID
        }
        return sessionId;
    }

    private boolean isGuestVisit(String uri, String method) {
        // Define guest visit patterns
        return ("GET".equals(method) && 
                (uri.equals("/") || uri.startsWith("/home") || uri.startsWith("/about") || 
                 uri.startsWith("/tools") || uri.startsWith("/blog") || uri.startsWith("/learn")));
    }

    private String getStackTrace(Exception ex) {
        if (ex == null) return null;
        
        StringBuilder sb = new StringBuilder();
        sb.append(ex.toString()).append("\n");
        
        for (StackTraceElement element : ex.getStackTrace()) {
            sb.append("\tat ").append(element.toString()).append("\n");
            if (sb.length() > 1000) { // Limit stack trace length
                sb.append("\t...").append("\n");
                break;
            }
        }
        
        return sb.toString();
    }
}
