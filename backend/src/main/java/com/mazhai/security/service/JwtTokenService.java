package com.mazhai.security.service;

import com.mazhai.meaf.entity.UserMaster;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * JWT Token Service with MEAF Integration
 * Generates secure JWT tokens with user entitlements
 */
@Service
@Slf4j
public class JwtTokenService {

    @Value("${jwt.secret:mazhai-super-secret-key-for-jwt-token-generation-2023}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400}") // 24 hours in seconds
    private Long jwtExpiration;

    @Value("${jwt.refresh-expiration:604800}") // 7 days in seconds
    private Long refreshExpiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * Generate JWT token with MEAF integration
     */
    public String generateToken(UserMaster user) {
        log.info("Generating JWT token for user: {}", user.getEmail());

        Map<String, Object> claims = new HashMap<>();
        
        // Standard claims
        claims.put("sub", user.getUserId().toString());
        claims.put("email", user.getEmail());
        claims.put("tier", user.getCurrentTier().getTierName());
        claims.put("tierId", user.getCurrentTier().getTierId().toString());
        
        // MEAF-specific claims
        claims.put("entitlements", getUserEntitlements(user));
        claims.put("permissions", getUserPermissions(user));
        claims.put("roles", getUserRoles(user));
        
        // Token metadata
        claims.put("iat", Date.from(Instant.now()));
        claims.put("jti", UUID.randomUUID().toString());
        
        // Expiration
        ZonedDateTime expirationTime = ZonedDateTime.now().plus(jwtExpiration, ChronoUnit.SECONDS);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getUserId().toString())
                .setIssuedAt(Date.from(Instant.now()))
                .setExpiration(Date.from(expirationTime.toInstant()))
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * Generate test JWT token without user entity
     */
    public String generateTestToken(String email, String tier) {
        log.info("Generating test JWT token for email: {}", email);

        Map<String, Object> claims = new HashMap<>();
        
        // Standard claims
        claims.put("sub", UUID.randomUUID().toString());
        claims.put("email", email);
        claims.put("tier", tier);
        
        // Token metadata
        claims.put("iat", Date.from(Instant.now()));
        claims.put("jti", UUID.randomUUID().toString());
        
        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(Date.from(Instant.now().plusSeconds(jwtExpiration)))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Extract email from JWT token
     */
    public String extractEmail(String token) {
        Claims claims = extractClaims(token);
        return claims.get("email", String.class);
    }
    public String generateRefreshToken(UserMaster user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", user.getUserId().toString());
        claims.put("type", "refresh");
        claims.put("jti", UUID.randomUUID().toString());
        
        ZonedDateTime expirationTime = ZonedDateTime.now().plus(refreshExpiration, ChronoUnit.SECONDS);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getUserId().toString())
                .setIssuedAt(Date.from(Instant.now()))
                .setExpiration(Date.from(expirationTime.toInstant()))
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * Validate JWT token
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            log.warn("JWT token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Extract claims from token
     */
    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Extract user ID from token
     */
    public UUID extractUserId(String token) {
        Claims claims = extractClaims(token);
        return UUID.fromString(claims.getSubject());
    }

    /**
     * Extract user tier from token
     */
    public String extractUserTier(String token) {
        Claims claims = extractClaims(token);
        return claims.get("tier", String.class);
    }

    /**
     * Check if token is expired
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = extractClaims(token);
            return claims.getExpiration().before(Date.from(Instant.now()));
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Get user entitlements for MEAF integration
     */
    private Map<String, Object> getUserEntitlements(UserMaster user) {
        Map<String, Object> entitlements = new HashMap<>();
        
        // Basic entitlements based on tier
        String tierName = user.getCurrentTier().getTierName();
        
        switch (tierName) {
            case "FREE":
                entitlements.put("canView", true);
                entitlements.put("canCreate", false);
                entitlements.put("hasAds", true);
                entitlements.put("maxBlogs", 0);
                break;
            case "PRO":
                entitlements.put("canView", true);
                entitlements.put("canCreate", true);
                entitlements.put("hasAds", false);
                entitlements.put("maxBlogs", 10);
                break;
            case "PREMIUM":
                entitlements.put("canView", true);
                entitlements.put("canCreate", true);
                entitlements.put("hasAds", false);
                entitlements.put("maxBlogs", -1); // Unlimited
                entitlements.put("canModerate", true);
                break;
        }
        
        return entitlements;
    }

    /**
     * Get user permissions
     */
    private Map<String, Boolean> getUserPermissions(UserMaster user) {
        Map<String, Boolean> permissions = new HashMap<>();
        
        String tierName = user.getCurrentTier().getTierName();
        
        // Base permissions
        permissions.put("READ_BLOGS", true);
        permissions.put("VIEW_CONTENT", true);
        
        // Tier-specific permissions
        if (!"FREE".equals(tierName)) {
            permissions.put("CREATE_BLOGS", true);
            permissions.put("EDIT_OWN_BLOGS", true);
        }
        
        if ("PREMIUM".equals(tierName)) {
            permissions.put("MODERATE_COMMENTS", true);
            permissions.put("FEATURE_BLOGS", true);
        }
        
        return permissions;
    }

    /**
     * Get user roles (placeholder for future role system)
     */
    private Map<String, String> getUserRoles(UserMaster user) {
        Map<String, String> roles = new HashMap<>();
        
        // Add role based on tier
        roles.put("tier", user.getCurrentTier().getSlug());
        
        // TODO: Add additional roles from user_role table when implemented
        
        return roles;
    }

    /**
     * Refresh JWT token
     */
    public String refreshToken(String refreshToken) {
        if (!validateToken(refreshToken)) {
            throw new SecurityException("Invalid refresh token");
        }
        
        Claims claims = extractClaims(refreshToken);
        
        if (!"refresh".equals(claims.get("type"))) {
            throw new SecurityException("Not a refresh token");
        }
        
        UUID userId = UUID.fromString(claims.getSubject());
        
        // TODO: Load user from database and generate new token
        // For now, return the same token
        return generateTokenFromClaims(claims);
    }

    private String generateTokenFromClaims(Claims claims) {
        Map<String, Object> newClaims = new HashMap<>(claims);
        newClaims.remove("exp");
        newClaims.remove("iat");
        newClaims.put("iat", Date.from(Instant.now()));
        newClaims.put("jti", UUID.randomUUID().toString());
        
        ZonedDateTime expirationTime = ZonedDateTime.now().plus(jwtExpiration, ChronoUnit.SECONDS);
        
        return Jwts.builder()
                .setClaims(newClaims)
                .setSubject(claims.getSubject())
                .setIssuedAt(Date.from(Instant.now()))
                .setExpiration(Date.from(expirationTime.toInstant()))
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }
}
