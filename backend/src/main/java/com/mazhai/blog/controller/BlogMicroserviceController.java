package com.mazhai.blog.controller;

import com.mazhai.blog.service.BlogMicroservice;
import com.mazhai.content.entity.ContentBase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * Blog Microservice Controller - MEAF Integrated Blog API
 * Handles tier-based access control and blog operations
 */
@RestController
@RequestMapping("/api/blog-microservice")
@RequiredArgsConstructor
@Slf4j
public class BlogMicroserviceController {

    private final BlogMicroservice blogMicroservice;

    @GetMapping("/{slug}")
    public ResponseEntity<?> getBlogBySlug(@PathVariable String slug, HttpServletRequest request) {
        String userId = getCurrentUserId(request);
        log.info("Microservice: Fetching blog: {} for user: {}", slug, userId);
        
        var result = blogMicroservice.getBlogBySlug(slug, userId);
        
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getData());
        } else if (result.getMessage().contains("not found")) {
            return ResponseEntity.notFound().build();
        } else if (result.getMessage().contains("tier")) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", result.getMessage(), "tier_required", "PREMIUM"));
        } else {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", result.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllBlogs(HttpServletRequest request) {
        String userId = getCurrentUserId(request);
        log.info("Microservice: Fetching all blogs for user: {}", userId);
        
        var result = blogMicroservice.getAllBlogs(userId);
        
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getData());
        } else if (result.getMessage().contains("tier")) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", result.getMessage(), "tier_required", "PREMIUM"));
        } else {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", result.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createBlog(@RequestBody ContentBase blog, HttpServletRequest request) {
        String userId = getCurrentUserId(request);
        log.info("Microservice: Creating blog for user: {}", userId);
        
        var result = blogMicroservice.createBlog(blog, userId);
        
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getData());
        } else if (result.getMessage().contains("tier")) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", result.getMessage(), "tier_required", "PREMIUM"));
        } else {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", result.getMessage()));
        }
    }

    @PostMapping("/{blogId}/interact")
    public ResponseEntity<?> addInteraction(@PathVariable String blogId, 
                                         @RequestBody Map<String, String> request,
                                         HttpServletRequest httpRequest) {
        String userId = getCurrentUserId(httpRequest);
        String interactionType = request.get("interactionType");
        String content = request.get("content");
        
        log.info("Microservice: Adding interaction: {} to blog: {} for user: {}", 
                interactionType, blogId, userId);
        
        var result = blogMicroservice.addInteraction(blogId, interactionType, content, userId);
        
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getData());
        } else if (result.getMessage().contains("tier")) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", result.getMessage(), "tier_required", "PREMIUM"));
        } else {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", result.getMessage()));
        }
    }

    @GetMapping("/user/{userId}/blogs")
    public ResponseEntity<?> getUserBlogs(@PathVariable String userId, HttpServletRequest request) {
        String currentUserId = getCurrentUserId(request);
        log.info("Microservice: Fetching blogs for user: {} by: {}", userId, currentUserId);
        
        // Only allow users to see their own blogs or admins to see any
        if (!currentUserId.equals(userId) && !isAdmin(currentUserId)) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "You can only view your own blogs"));
        }
        
        // This would be implemented in the service
        return ResponseEntity.ok(Map.of("message", "User blogs endpoint - to be implemented"));
    }

    @PutMapping("/{blogId}")
    public ResponseEntity<?> updateBlog(@PathVariable String blogId, 
                                       @RequestBody ContentBase blog,
                                       HttpServletRequest request) {
        String userId = getCurrentUserId(request);
        log.info("Microservice: Updating blog: {} for user: {}", blogId, userId);
        
        // Check if user can edit this blog
        var accessResult = blogMicroservice.getBlogBySlug(blogId, userId);
        if (!accessResult.isSuccess()) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "You cannot edit this blog"));
        }
        
        if (!accessResult.getData().isCanEdit()) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "Your tier does not allow blog editing"));
        }
        
        // Update logic would be implemented
        return ResponseEntity.ok(Map.of("message", "Blog update endpoint - to be implemented"));
    }

    @DeleteMapping("/{blogId}")
    public ResponseEntity<?> deleteBlog(@PathVariable String blogId, HttpServletRequest request) {
        String userId = getCurrentUserId(request);
        log.info("Microservice: Deleting blog: {} for user: {}", blogId, userId);
        
        // Check if user can delete this blog
        var accessResult = blogMicroservice.getBlogBySlug(blogId, userId);
        if (!accessResult.isSuccess()) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "You cannot delete this blog"));
        }
        
        if (!accessResult.getData().isCanEdit()) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "Your tier does not allow blog deletion"));
        }
        
        // Delete logic would be implemented
        return ResponseEntity.ok(Map.of("message", "Blog deletion endpoint - to be implemented"));
    }

    @GetMapping("/tier-info")
    public ResponseEntity<?> getTierInfo(HttpServletRequest request) {
        String userId = getCurrentUserId(request);
        log.info("Microservice: Getting tier info for user: {}", userId);
        
        try {
            // This would use MEAF service to get user tier info
            return ResponseEntity.ok(Map.of(
                "message", "Tier info endpoint - to be implemented",
                "userId", userId,
                "note", "This will return user tier and blog permissions"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to get tier info: " + e.getMessage()));
        }
    }

    @PostMapping("/upgrade-tier")
    public ResponseEntity<?> upgradeTier(HttpServletRequest request) {
        String userId = getCurrentUserId(request);
        log.info("Microservice: Tier upgrade request for user: {}", userId);
        
        return ResponseEntity.ok(Map.of(
            "message", "Tier upgrade endpoint - to be implemented",
            "userId", userId,
            "note", "This will handle PREMIUM tier upgrade for blog authoring"
        ));
    }

    // Helper methods
    
    private String getCurrentUserId(HttpServletRequest request) {
        // In a real implementation, this would extract user ID from JWT token
        // For demo purposes, return Dhamodaran's ID
        return "550e8400-e29b-41d4-a716-446655440001";
    }
    
    private boolean isAdmin(String userId) {
        // In a real implementation, this would check if user has ADMIN role
        return userId.equals("550e8400-e29b-41d4-a716-446655440001"); // Dhamodaran is admin
    }
}
