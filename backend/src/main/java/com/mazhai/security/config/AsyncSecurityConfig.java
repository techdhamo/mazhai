package com.mazhai.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Async Configuration for Security Services
 * Configures dedicated thread pool for password encryption
 */
@Configuration
@EnableAsync
public class AsyncSecurityConfig {

    /**
     * Dedicated executor for password encryption operations
     * Prevents blocking the main application threads during encryption
     */
    @Bean(name = "passwordEncryptionExecutor")
    public Executor passwordEncryptionExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // Core thread pool size - minimum threads always available
        executor.setCorePoolSize(2);
        
        // Max thread pool size - maximum threads for peak load
        executor.setMaxPoolSize(5);
        
        // Queue capacity - number of tasks that can be queued
        executor.setQueueCapacity(100);
        
        // Thread name prefix for easy identification in logs
        executor.setThreadNamePrefix("PasswordEncryption-");
        
        // Initialize executor
        executor.initialize();
        
        return executor;
    }

    /**
     * Dedicated executor for security audit operations
     * Ensures audit logging doesn't impact main application performance
     */
    @Bean(name = "securityAuditExecutor")
    public Executor securityAuditExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(3);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("SecurityAudit-");
        executor.initialize();
        
        return executor;
    }

    /**
     * Dedicated executor for security event processing
     * Handles security events asynchronously
     */
    @Bean(name = "securityEventExecutor")
    public Executor securityEventExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("SecurityEvent-");
        executor.initialize();
        
        return executor;
    }
}
