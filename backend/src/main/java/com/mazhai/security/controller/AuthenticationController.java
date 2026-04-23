package com.mazhai.security.controller;

import com.mazhai.meaf.entity.UserMaster;
import com.mazhai.security.dto.LoginRequest;
import com.mazhai.security.dto.LoginResponse;
import com.mazhai.security.dto.RegistrationRequest;
import com.mazhai.security.dto.RegistrationResponse;
import com.mazhai.security.service.AsyncPasswordEncryptionService;
import com.mazhai.security.service.SecureLoginService;
import com.mazhai.security.service.JwtTokenService;
import com.mazhai.meaf.repository.UserMasterRepository;
import com.mazhai.meaf.repository.TierMasterRepository;
import com.mazhai.notification.service.EmailService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.UUID;

/**
 * Authentication Controller
 * Handles async registration and synchronous login with proper security
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"https://mazhai.org", "http://localhost:3000"}, allowCredentials = "true")
public class AuthenticationController {

    private final AsyncPasswordEncryptionService passwordEncryptionService;
    private final SecureLoginService secureLoginService;
    private final JwtTokenService jwtTokenService;
    private final UserMasterRepository userMasterRepository;
    private final TierMasterRepository tierMasterRepository;
    private final EmailService emailService;

    /**
     * Register new user with async password encryption
     */
    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> registerUser(
            @Valid @RequestBody RegistrationRequest registrationRequest,
            HttpServletRequest httpRequest) {
        
        log.info("Starting user registration for email: {}", registrationRequest.getEmail());
        
        try {
            // Get client IP and User-Agent
            String ipAddress = getClientIpAddress(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");
            
            // Check if user already exists
            if (userMasterRepository.existsByEmail(registrationRequest.getEmail())) {
                return ResponseEntity.badRequest()
                        .body(RegistrationResponse.builder()
                                .success(false)
                                .message("Email already registered")
                                .build());
            }
            
            // Create user with FREE tier
            UserMaster user = createUser(registrationRequest);
            UserMaster savedUser = userMasterRepository.save(user);
            
            // Trigger async password encryption
            passwordEncryptionService.encryptPasswordAsync(
                    savedUser.getUserId(),
                    registrationRequest.getPassword(),
                    ipAddress,
                    userAgent
            );
            
            // Generate JWT token for immediate access
            String jwtToken = jwtTokenService.generateToken(savedUser);
            
            // Send welcome email asynchronously
            try {
                emailService.sendWelcomeEmail(savedUser);
            } catch (Exception e) {
                log.warn("Failed to send welcome email to {}: {}", savedUser.getEmail(), e.getMessage());
                // Don't fail registration due to email issues
            }
            
            log.info("User registration completed successfully for: {}", registrationRequest.getEmail());
            
            return ResponseEntity.ok(RegistrationResponse.builder()
                    .success(true)
                    .message("Registration successful! Your account is being secured.")
                    .userId(savedUser.getUserId())
                    .email(savedUser.getEmail())
                    .tier(savedUser.getCurrentTier().getTierName())
                    .token(jwtToken)
                    .requiresPasswordSecuring(true)
                    .securityMessage("Your password is being encrypted for maximum security. You can login immediately.")
                    .build());
                    
        } catch (Exception e) {
            log.error("Registration failed for email: {}", registrationRequest.getEmail(), e);
            return ResponseEntity.badRequest()
                    .body(RegistrationResponse.builder()
                            .success(false)
                            .message("Registration failed: " + e.getMessage())
                            .build());
        }
    }

    /**
     * Login user with synchronous validation
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest httpRequest) {
        
        log.info("Login attempt for email: {}", loginRequest.getEmail());
        
        try {
            String ipAddress = getClientIpAddress(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");
            
            // Check if user can login (not locked, password encrypted)
            String securityStatus = secureLoginService.getLoginSecurityStatus(loginRequest.getEmail());
            
            if ("LOCKED".equals(securityStatus)) {
                return ResponseEntity.status(423)
                        .body(LoginResponse.builder()
                                .message("Account is temporarily locked due to security concerns")
                                .securityStatus("LOCKED")
                                .build());
            }
            
            if ("SECURING".equals(securityStatus)) {
                return ResponseEntity.status(202)
                        .body(LoginResponse.builder()
                                .message("Your account is being secured. Please try again in a few moments.")
                                .securityStatus("SECURING")
                                .build());
            }
            
            if ("NOT_FOUND".equals(securityStatus)) {
                return ResponseEntity.badRequest()
                        .body(LoginResponse.builder()
                                .message("User not found")
                                .securityStatus("NOT_FOUND")
                                .build());
            }
            
            // Perform secure login validation
            LoginResponse loginResponse = secureLoginService.authenticateUser(
                    loginRequest, ipAddress, userAgent);
            
            log.info("Login successful for email: {}", loginRequest.getEmail());
            return ResponseEntity.ok(loginResponse);
            
        } catch (SecurityException e) {
            log.warn("Login failed for email: {} - {}", loginRequest.getEmail(), e.getMessage());
            return ResponseEntity.badRequest()
                    .body(LoginResponse.builder()
                            .message(e.getMessage())
                            .securityStatus("FAILED")
                            .build());
        } catch (Exception e) {
            log.error("Login error for email: {}", loginRequest.getEmail(), e);
            return ResponseEntity.internalServerError()
                    .body(LoginResponse.builder()
                            .message("Login failed due to system error")
                            .securityStatus("ERROR")
                            .build());
        }
    }

    /**
     * Check password encryption status
     */
    @GetMapping("/encryption-status/{userId}")
    public ResponseEntity<RegistrationResponse> checkEncryptionStatus(@PathVariable UUID userId) {
        try {
            String status = passwordEncryptionService.getEncryptionStatus(userId);
            boolean isCompleted = passwordEncryptionService.isPasswordEncryptionCompleted(userId);
            
            return ResponseEntity.ok(RegistrationResponse.builder()
                    .success(true)
                    .encryptionStatus(status)
                    .requiresPasswordSecuring(!isCompleted)
                    .message(isCompleted ? 
                            "Password encryption completed successfully" : 
                            "Password encryption is in progress")
                    .build());
                    
        } catch (Exception e) {
            log.error("Failed to check encryption status for user: {}", userId, e);
            return ResponseEntity.badRequest()
                    .body(RegistrationResponse.builder()
                            .success(false)
                            .message("Failed to check encryption status")
                            .build());
        }
    }

    /**
     * Retry password encryption if it failed
     */
    @PostMapping("/retry-encryption/{userId}")
    public ResponseEntity<RegistrationResponse> retryEncryption(
            @PathVariable UUID userId,
            @RequestBody RegistrationRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            String ipAddress = getClientIpAddress(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");
            
            passwordEncryptionService.retryPasswordEncryption(
                    userId, request.getPassword(), ipAddress, userAgent);
            
            return ResponseEntity.ok(RegistrationResponse.builder()
                    .success(true)
                    .message("Password encryption retry initiated")
                    .requiresPasswordSecuring(true)
                    .build());
                    
        } catch (Exception e) {
            log.error("Failed to retry encryption for user: {}", userId, e);
            return ResponseEntity.badRequest()
                    .body(RegistrationResponse.builder()
                            .success(false)
                            .message("Failed to retry encryption: " + e.getMessage())
                            .build());
        }
    }

    /**
     * Validate JWT token
     */
    @PostMapping("/validate-token")
    public ResponseEntity<?> validateToken(@RequestBody String token) {
        try {
            boolean isValid = jwtTokenService.validateToken(token);
            
            if (isValid) {
                UUID userId = jwtTokenService.extractUserId(token);
                String tier = jwtTokenService.extractUserTier(token);
                
                return ResponseEntity.ok()
                        .body(LoginResponse.builder()
                                .userId(userId)
                                .tier(tier)
                                .securityStatus("VALID")
                                .message("Token is valid")
                                .build());
            } else {
                return ResponseEntity.badRequest()
                        .body(LoginResponse.builder()
                                .securityStatus("INVALID")
                                .message("Token is invalid or expired")
                                .build());
            }
            
        } catch (Exception e) {
            log.error("Token validation failed", e);
            return ResponseEntity.badRequest()
                    .body(LoginResponse.builder()
                            .securityStatus("ERROR")
                            .message("Token validation failed")
                            .build());
        }
    }

    /**
     * Create user from registration request
     */
    private UserMaster createUser(RegistrationRequest request) {
        UserMaster user = new UserMaster();
        user.setUserId(UUID.randomUUID());
        user.setEmail(request.getEmail());
        user.setEmailConsent(request.getEmailConsent());
        user.setNotificationConsent(request.getNotificationConsent() != null ? request.getNotificationConsent() : false);
        
        // Set FREE tier by default
        tierMasterRepository.findByTierName("FREE")
                .ifPresentOrElse(
                        user::setCurrentTier,
                        () -> {
                            throw new RuntimeException("FREE tier not found");
                        }
                );
        
        return user;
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
}
