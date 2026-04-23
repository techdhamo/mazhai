package com.mazhai.blog.service;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Ad Service - Manages advertisements for FREE tier users
 */
@Service
@Slf4j
public class AdService {

    private final Random random = new Random();

    /**
     * Get ads for a blog page based on user tier
     */
    public AdResponse getAdsForBlog(String userTier, String blogSlug) {
        log.info("Getting ads for blog: {} with user tier: {}", blogSlug, userTier);
        
        if (!"FREE".equals(userTier)) {
            return new AdResponse(false, List.of(), "No ads for premium users");
        }
        
        List<Ad> ads = generateRelevantAds(blogSlug);
        return new AdResponse(true, ads, "Ads displayed for FREE tier");
    }

    /**
     * Track ad impression
     */
    public void trackAdImpression(String adId, String userId, String blogSlug) {
        log.info("Tracking ad impression: {} for user: {} on blog: {}", adId, userId, blogSlug);
        // In a real implementation, this would save to database
        // adImpressionRepository.save(new AdImpression(adId, userId, blogSlug, new Date()));
    }

    /**
     * Track ad click
     */
    public void trackAdClick(String adId, String userId, String blogSlug) {
        log.info("Tracking ad click: {} for user: {} on blog: {}", adId, userId, blogSlug);
        // In a real implementation, this would save to database
        // adClickRepository.save(new AdClick(adId, userId, blogSlug, new Date()));
    }

    /**
     * Get ad performance metrics
     */
    public AdMetrics getAdMetrics(String userId) {
        log.info("Getting ad metrics for user: {}", userId);
        
        // In a real implementation, this would calculate from database
        return new AdMetrics(
            1000L, // impressions
            50L,   // clicks
            5.0,   // ctr
            "$2.50" // revenue
        );
    }

    private List<Ad> generateRelevantAds(String blogSlug) {
        // Generate ads based on blog content
        if (blogSlug.contains("java") || blogSlug.contains("programming")) {
            return Arrays.asList(
                new Ad("ad1", "Premium Java Course", "Master Java with our comprehensive course", 
                      "https://mazhai.org/premium/java-course", "EDUCATION", "java-course"),
                new Ad("ad2", "Development Tools", "Get the best tools for Java development", 
                      "https://mazhai.org/tools/java-dev", "TOOLS", "dev-tools"),
                new Ad("ad3", "Cloud Hosting", "Deploy your Java apps to the cloud", 
                      "https://mazhai.org/cloud/java-hosting", "HOSTING", "cloud-hosting")
            );
        } else {
            return Arrays.asList(
                new Ad("ad4", "Upgrade to Premium", "Remove ads and unlock all features", 
                      "https://mazhai.org/upgrade", "UPGRADE", "premium-upgrade"),
                new Ad("ad5", "Mazhai Tools", "Explore our complete tool suite", 
                      "https://mazhai.org/tools", "TOOLS", "tools-suite")
            );
        }
    }

    // Data classes
    
    @Data
    public static class AdResponse {
        private final boolean showAds;
        private final List<Ad> ads;
        private final String message;
        
        public AdResponse(boolean showAds, List<Ad> ads, String message) {
            this.showAds = showAds;
            this.ads = ads;
            this.message = message;
        }
    }

    @Data
    public static class Ad {
        private final String id;
        private final String title;
        private final String description;
        private final String targetUrl;
        private final String category;
        private final String type;
        
        public Ad(String id, String title, String description, String targetUrl, String category, String type) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.targetUrl = targetUrl;
            this.category = category;
            this.type = type;
        }
    }

    @Data
    public static class AdMetrics {
        private final Long impressions;
        private final Long clicks;
        private final Double ctr;
        private final String revenue;
        
        public AdMetrics(Long impressions, Long clicks, Double ctr, String revenue) {
            this.impressions = impressions;
            this.clicks = clicks;
            this.ctr = ctr;
            this.revenue = revenue;
        }
    }
}
