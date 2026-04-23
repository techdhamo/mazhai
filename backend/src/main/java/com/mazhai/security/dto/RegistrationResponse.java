package com.mazhai.security.dto;

import lombok.Builder;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Registration Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationResponse {

    private boolean success;
    
    private String message;
    
    private UUID userId;
    
    private String email;
    
    private String tier;
    
    private String token;
    
    private boolean requiresPasswordSecuring;
    
    private String securityMessage;
    
    private String encryptionStatus;
    
    private Long expiresIn;
    
    private String refreshToken;
}
