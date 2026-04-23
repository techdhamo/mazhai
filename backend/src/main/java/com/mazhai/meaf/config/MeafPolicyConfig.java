package com.mazhai.meaf.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.HashMap;

/**
 * MEAF Policy Configuration for entire Mazhai ecosystem
 * Defines access policies, entitlements, and governance rules
 */
@Configuration
@ConfigurationProperties(prefix = "meaf")
@Data
public class MeafPolicyConfig {

    /**
     * Global MEAF settings
     */
    private boolean enabled = true;
    private String defaultTier = "GUEST";
    private boolean auditEnabled = true;
    private boolean cacheEnabled = true;

    /**
     * Domain configurations
     */
    private Map<String, DomainConfig> domains = new HashMap<>();

    /**
     * Tier configurations
     */
    private Map<String, TierConfig> tiers = new HashMap<>();

    /**
     * Policy configurations
     */
    private Map<String, PolicyConfig> policies = new HashMap<>();

    public MeafPolicyConfig() {
        initializeDefaults();
    }

    private void initializeDefaults() {
        // Initialize domain configurations
        domains.put("tools", DomainConfig.builder()
            .name("Developer Tools")
            .description("Privacy-first development utilities")
            .publicAccess(true)
            .defaultFeatures("view,generate,export")
            .build());

        domains.put("tutorials", DomainConfig.builder()
            .name("Learning Tutorials")
            .description("Comprehensive tutorial ecosystem")
            .publicAccess(true)
            .defaultFeatures("view,browse,search")
            .build());

        domains.put("ai", DomainConfig.builder()
            .name("AI Services")
            .description("AI-powered tools and agents")
            .publicAccess(false)
            .defaultFeatures("basic-generation")
            .build());

        domains.put("user", DomainConfig.builder()
            .name("User Management")
            .description("Authentication and user services")
            .publicAccess(true)
            .defaultFeatures("login,register,profile")
            .build());

        // Initialize tier configurations
        tiers.put("GUEST", TierConfig.builder()
            .name("Guest")
            .description("Guest access with basic features")
            .level(1)
            .maxRequestsPerHour(100)
            .features(Map.of(
                "tools", "view,generate-basic",
                "tutorials", "view-basic,browse",
                "ai", "basic-generation,limited-requests",
                "user", "login,register"
            ))
            .build());

        tiers.put("FREE", TierConfig.builder()
            .name("Free")
            .description("Free tier with enhanced features")
            .level(2)
            .maxRequestsPerHour(1000)
            .features(Map.of(
                "tools", "view,generate,export,bookmark",
                "tutorials", "view-all,browse,search,bookmark,generate-simple",
                "ai", "advanced-generation,standard-requests,code-explanation",
                "user", "login,register,profile,settings"
            ))
            .build());

        tiers.put("PRO", TierConfig.builder()
            .name("Professional")
            .description("Professional tier with full access")
            .level(3)
            .maxRequestsPerHour(10000)
            .features(Map.of(
                "tools", "view,generate,export,bookmark,advanced,unlimited",
                "tutorials", "view-all,browse,search,bookmark,generate-advanced,create,manage",
                "ai", "unlimited-generation,priority-processing,custom-models,batch-processing",
                "user", "login,register,profile,settings,analytics,api-access"
            ))
            .build());

        // Initialize policy configurations
        policies.put("privacy", PolicyConfig.builder()
            .name("Privacy Policy")
            .description("Data privacy and protection")
            .enforced(true)
            .rules(Map.of(
                "data-retention", "30-days",
                "data-encryption", "required",
                "user-consent", "required",
                "data-minimization", "required"
            ))
            .build());

        policies.put("security", PolicyConfig.builder()
            .name("Security Policy")
            .description("Security requirements and standards")
            .enforced(true)
            .rules(Map.of(
                "authentication", "required",
                "authorization", "meaf-based",
                "encryption", "aes-256",
                "audit-logging", "required"
            ))
            .build());

        policies.put("usage", PolicyConfig.builder()
            .name("Usage Policy")
            .description("Fair usage and rate limiting")
            .enforced(true)
            .rules(Map.of(
                "rate-limiting", "per-tier",
                "fair-use", "required",
                "content-filtering", "automatic",
                "abuse-prevention", "active"
            ))
            .build());
    }

    @Data
    public static class DomainConfig {
        private String name;
        private String description;
        private boolean publicAccess;
        private String defaultFeatures;
    }

    @Data
    public static class TierConfig {
        private String name;
        private String description;
        private int level;
        private int maxRequestsPerHour;
        private Map<String, String> features;
    }

    @Data
    public static class PolicyConfig {
        private String name;
        private String description;
        private boolean enforced;
        private Map<String, String> rules;
    }
}
