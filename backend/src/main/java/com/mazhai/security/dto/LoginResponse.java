package com.mazhai.security.dto;

import lombok.Builder;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Login Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private UUID userId;
    
    private String email;
    
    private String tier;
    
    private String token;
    
    private String message;
    
    private ZonedDateTime loginTime;
    
    private Long expiresIn;
    
    private String refreshToken;
    
    private boolean requiresPasswordChange;
    
    private String securityStatus;
    
    private Integer remainingFailedAttempts;
}
