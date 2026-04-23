package com.mazhai.audit.config;

import com.mazhai.audit.interceptor.AuditInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Audit Configuration
 * Registers audit interceptor for comprehensive activity logging
 */
@Configuration
@RequiredArgsConstructor
public class AuditConfig implements WebMvcConfigurer {

    private final AuditInterceptor auditInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(auditInterceptor)
                .addPathPatterns("/**") // Intercept all requests
                .excludePathPatterns(
                        "/actuator/**",      // Health checks
                        "/metrics/**",        // Metrics endpoints
                        "/favicon.ico",       // Static resources
                        "/static/**",         // Static resources
                        "/css/**",            // CSS files
                        "/js/**",             // JavaScript files
                        "/images/**",         // Image files
                        "/error"              // Error pages
                );
    }
}
