package com.mazhai.meaf.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mazhai.meaf.dto.EntitlementRow;
import com.mazhai.meaf.dto.SEMResponse;
import com.mazhai.meaf.entity.UserMaster;
import com.mazhai.meaf.repository.EntitlementRepository;
import com.mazhai.meaf.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * SEM (Signed Entitlement Manifest) Generation Service
 * Uses recursive CTE to flatten 8-level hierarchy
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SEMService {

    private final EntitlementRepository entitlementRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Value("${meaf.jwt.secret}")
    private String jwtSecret;

    @Value("${meaf.jwt.expiration}")
    private Long jwtExpiration;

    @Value("${meaf.sem.version}")
    private String semVersion;

    /**
     * Generate SEM for user using recursive CTE
     */
    @Cacheable(value = "sem-cache", key = "#userId")
    public SEMResponse generateSEM(UUID userId) {
        try {
            // Get user
            Optional<UserMaster> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return SEMResponse.builder()
                    .success(false)
                    .error("User not found")
                    .build();
            }

            UserMaster user = userOpt.get();
            Integer tierId = user.getCurrentTier().getTierId();
            String tierName = user.getCurrentTier().getTierName();

            // Execute recursive CTE
            List<Object[]> rows = entitlementRepository.generateUserSEM(userId, tierId);

            // Convert to grants map
            Map<String, Map<String, Object>> grants = new HashMap<>();
            for (Object[] row : rows) {
                String path = (String) row[0];
                Boolean isEnabled = (Boolean) row[1];
                String attributeValueJson = (String) row[2];
                String source = (String) row[3];

                Map<String, Object> grant = new HashMap<>();
                grant.put("allowed", isEnabled);
                
                // Parse attribute value JSON
                Map<String, Object> attributes = new HashMap<>();
                if (attributeValueJson != null && !attributeValueJson.isEmpty()) {
                    try {
                        attributes = objectMapper.readValue(attributeValueJson, Map.class);
                    } catch (JsonProcessingException e) {
                        log.warn("Failed to parse attribute value for path {}: {}", path, e.getMessage());
                    }
                }
                grant.put("attributes", attributes);
                
                grants.put(path, grant);
            }

            // Build manifest
            Map<String, Object> manifest = new HashMap<>();
            manifest.put("userId", userId.toString());
            manifest.put("tier", tierName);
            manifest.put("issuedAt", System.currentTimeMillis());
            manifest.put("expiresAt", System.currentTimeMillis() + jwtExpiration);
            manifest.put("version", semVersion);
            manifest.put("grants", grants);
            manifest.put("overrides", new ArrayList<>()); // Already merged in CTE

            // Sign with JWT
            String semToken = Jwts.builder()
                .claim("manifest", manifest)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(SignatureAlgorithm.HS256, jwtSecret)
                .compact();

            return SEMResponse.builder()
                .success(true)
                .sem(semToken)
                .version(semVersion)
                .expiresIn(jwtExpiration)
                .grantsCount(grants.size())
                .build();

        } catch (Exception e) {
            log.error("Error generating SEM for user {}: {}", userId, e.getMessage(), e);
            return SEMResponse.builder()
                .success(false)
                .error("Failed to generate SEM: " + e.getMessage())
                .build();
        }
    }

    /**
     * Check access for user
     */
    public boolean checkAccess(UUID userId, Integer tierId, String path) {
        try {
            Boolean result = entitlementRepository.checkAccess(userId, tierId, path);
            return result != null && result;
        } catch (Exception e) {
            log.error("Error checking access for user {} path {}: {}", userId, path, e.getMessage());
            return false;
        }
    }

    /**
     * Get attribute value for user
     */
    public Map<String, Object> getAttributeValue(UUID userId, Integer tierId, String attributePath) {
        try {
            String json = entitlementRepository.getAttributeValue(userId, tierId, attributePath);
            if (json != null && !json.isEmpty()) {
                return objectMapper.readValue(json, Map.class);
            }
        } catch (Exception e) {
            log.error("Error getting attribute for user {} path {}: {}", userId, attributePath, e.getMessage());
        }
        return new HashMap<>();
    }
}
