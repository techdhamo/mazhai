package com.mazhai.security.service;

import com.mazhai.meaf.entity.UserSecret;
import com.mazhai.meaf.entity.UserMaster;
import com.mazhai.meaf.repository.UserSecretRepository;
import com.mazhai.meaf.repository.UserMasterRepository;
import com.mazhai.security.dto.LoginRequest;
import com.mazhai.security.dto.LoginResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Secure Login Service
 * Handles synchronous login validation with proper user feedback
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SecureLoginService {

    private final UserSecretRepository userSecretRepository;
    private final UserMasterRepository userMasterRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordAuditService passwordAuditService;
    private final JwtTokenService jwtTokenService;

    /**
     * Authenticate user with proper security validation
     */
    @Transactional
    public LoginResponse authenticateUser(LoginRequest loginRequest, String ipAddress, String userAgent) {
        
        log.info("Starting authentication for user: {}", loginRequest.getEmail());
        
        // Step 1: Find user by email
        UserMaster user = userMasterRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new SecurityException("User not found"));
        
        // Step 2: Find user secret
        UserSecret userSecret = userSecretRepository.findByUserUserId(user.getUserId())
                .orElseThrow(() -> new SecurityException("User credentials not found"));
        
        // Step 3: Check if account is locked
        if (userSecret.isAccountLocked()) {
            long remainingLockTime = userSecret.getRemainingLockDuration();
            passwordAuditService.logLoginAttempt(
                user.getUserId(), 
                "FAILED", 
                "Account is locked. Remaining time: " + remainingLockTime + " seconds",
                ipAddress, 
                userAgent
            );
            throw new SecurityException("Account is temporarily locked. Please try again in " + remainingLockTime + " seconds.");
        }
        
        // Step 4: Check if password is properly encrypted
        if (!userSecret.isCredentialSecure()) {
            log.warn("Password encryption not completed for user: {}", user.getUserId());
            passwordAuditService.logLoginAttempt(
                user.getUserId(), 
                "FAILED", 
                "Password encryption not completed",
                ipAddress, 
                userAgent
            );
            throw new SecurityException("Your account is being secured. Please try again in a few moments.");
        }
        
        // Step 5: Validate password
        boolean passwordValid = validatePassword(loginRequest.getPassword(), userSecret);
        
        if (!passwordValid) {
            handleFailedLogin(userSecret, ipAddress, userAgent);
            throw new SecurityException("Invalid credentials");
        }
        
        // Step 6: Handle successful login
        return handleSuccessfulLogin(user, userSecret, ipAddress, userAgent);
    }
    
    /**
     * Validate password against stored hash
     */
    private boolean validatePassword(String plainPassword, UserSecret userSecret) {
        try {
            return passwordEncoder.matches(plainPassword, userSecret.getCredentialHash());
        } catch (Exception e) {
            log.error("Password validation failed for user: {}", userSecret.getUser().getUserId(), e);
            return false;
        }
    }
    
    /**
     * Handle failed login attempt
     */
    @Transactional
    private void handleFailedLogin(UserSecret userSecret, String ipAddress, String userAgent) {
        // Increment failed attempts
        userSecret.setFailedLoginAttempts(userSecret.getFailedLoginAttempts() + 1);
        
        // Lock account after 5 failed attempts for 30 minutes
        if (userSecret.getFailedLoginAttempts() >= 5) {
            userSecret.setAccountLockedUntil(ZonedDateTime.now().plusMinutes(30));
            passwordAuditService.logSecurityViolation(
                userSecret.getUser().getUserId(),
                "MULTIPLE_FAILED_LOGINS",
                "Account locked after 5 failed attempts",
                ipAddress,
                userAgent
            );
        }
        
        userSecretRepository.save(userSecret);
        
        passwordAuditService.logLoginAttempt(
            userSecret.getUser().getUserId(),
            "FAILED",
            "Invalid password. Attempt: " + userSecret.getFailedLoginAttempts(),
            ipAddress,
            userAgent
        );
    }
    
    /**
     * Handle successful login
     */
    @Transactional
    private LoginResponse handleSuccessfulLogin(UserMaster user, UserSecret userSecret, String ipAddress, String userAgent) {
        // Reset failed attempts
        userSecret.setFailedLoginAttempts(0);
        userSecret.setAccountLockedUntil(null);
        
        // Update login tracking
        userSecret.setLastSuccessfulLogin(ZonedDateTime.now());
        userSecret.setLastLoginIp(ipAddress);
        userSecret.setLastLoginUserAgent(userAgent);
        
        userSecretRepository.save(userSecret);
        
        // Generate JWT token with MEAF integration
        String jwtToken = jwtTokenService.generateToken(user);
        
        // Log successful login
        passwordAuditService.logLoginAttempt(
            user.getUserId(),
            "SUCCESS",
            "Login successful",
            ipAddress,
            userAgent
        );
        
        log.info("User authenticated successfully: {}", user.getEmail());
        
        return LoginResponse.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .tier(user.getCurrentTier().getSlug())
                .token(jwtToken)
                .message("Securely validated your information with encrypted data")
                .loginTime(ZonedDateTime.now())
                .build();
    }
    
    /**
     * Check if user can attempt login (not locked, password encrypted)
     */
    public boolean canUserLogin(String email) {
        return userMasterRepository.findByEmail(email)
                .flatMap(user -> userSecretRepository.findByUserUserId(user.getUserId()))
                .map(secret -> !secret.isAccountLocked() && secret.isCredentialSecure())
                .orElse(false);
    }
    
    /**
     * Get login security status for user
     */
    public String getLoginSecurityStatus(String email) {
        return userMasterRepository.findByEmail(email)
                .flatMap(user -> userSecretRepository.findByUserUserId(user.getUserId()))
                .map(secret -> {
                    if (secret.isAccountLocked()) {
                        return "LOCKED";
                    } else if (!secret.isCredentialSecure()) {
                        return "SECURING";
                    } else {
                        return "READY";
                    }
                })
                .orElse("NOT_FOUND");
    }
}
