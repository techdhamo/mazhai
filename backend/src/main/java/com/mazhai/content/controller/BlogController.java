package com.mazhai.content.controller;

import com.mazhai.content.entity.ContentBase;
import com.mazhai.content.entity.ContentInteraction;
import com.mazhai.content.service.BlogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Blog Controller - Handles blog API endpoints
 */
@RestController
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
@Slf4j
public class BlogController {

    private final BlogService blogService;

    @GetMapping("/{slug}")
    public ResponseEntity<?> getBlogBySlug(@PathVariable String slug) {
        log.info("Fetching blog by slug: {}", slug);
        
        try {
            return blogService.getBlogBySlug(slug)
                .map(blog -> {
                    // Increment view count
                    blogService.incrementViewCount(blog.getContentId());
                    return ResponseEntity.ok(blog);
                })
                .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("Error fetching blog: {}", slug, e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch blog: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<ContentBase>> getAllBlogs() {
        log.info("Fetching all published blogs");
        
        try {
            List<ContentBase> blogs = blogService.getAllPublishedBlogs();
            return ResponseEntity.ok(blogs);
        } catch (Exception e) {
            log.error("Error fetching all blogs", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{blogId}/interactions")
    public ResponseEntity<List<ContentInteraction>> getBlogInteractions(
            @PathVariable String blogId,
            @RequestParam(required = false) String interactionType) {
        log.info("Fetching interactions for blog: {} of type: {}", blogId, interactionType);
        
        try {
            List<ContentInteraction> interactions = blogService.getBlogInteractions(blogId, interactionType);
            return ResponseEntity.ok(interactions);
        } catch (Exception e) {
            log.error("Error fetching blog interactions", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/{blogId}/like")
    public ResponseEntity<?> likeBlog(@PathVariable String blogId) {
        log.info("Liking blog: {}", blogId);
        
        try {
            // In a real implementation, this would create a LIKE interaction
            // ContentInteraction like = new ContentInteraction();
            // like.setContentId(blogId);
            // like.setInteractionType("LIKE");
            // like.setUserId(getCurrentUserId());
            // contentInteractionService.saveInteraction(like);
            
            return ResponseEntity.ok(Map.of("message", "Blog liked successfully"));
        } catch (Exception e) {
            log.error("Error liking blog", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to like blog: " + e.getMessage()));
        }
    }

    @PostMapping("/{blogId}/comment")
    public ResponseEntity<?> commentOnBlog(@PathVariable String blogId, @RequestBody Map<String, String> request) {
        String comment = request.get("comment");
        log.info("Adding comment to blog: {}", blogId);
        
        try {
            // In a real implementation, this would create a COMMENT interaction
            // ContentInteraction comment = new ContentInteraction();
            // comment.setContentId(blogId);
            // comment.setInteractionType("COMMENT");
            // comment.setInteractionContent(comment);
            // comment.setUserId(getCurrentUserId());
            // contentInteractionService.saveInteraction(comment);
            
            return ResponseEntity.ok(Map.of("message", "Comment added successfully"));
        } catch (Exception e) {
            log.error("Error adding comment", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to add comment: " + e.getMessage()));
        }
    }

    @PostMapping("/{blogId}/share")
    public ResponseEntity<?> shareBlog(@PathVariable String blogId, @RequestBody Map<String, String> request) {
        String platform = request.get("platform");
        log.info("Sharing blog: {} on platform: {}", blogId, platform);
        
        try {
            // In a real implementation, this would create a SHARE interaction
            // ContentInteraction share = new ContentInteraction();
            // share.setContentId(blogId);
            // share.setInteractionType("SHARE");
            // share.setUserId(getCurrentUserId());
            // share.setPlatform(platform);
            // contentInteractionService.saveInteraction(share);
            
            return ResponseEntity.ok(Map.of("message", "Blog shared successfully"));
        } catch (Exception e) {
            log.error("Error sharing blog", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to share blog: " + e.getMessage()));
        }
    }

    // Helper method to get current user ID (in real implementation, would get from security context)
    private String getCurrentUserId() {
        return "550e8400-e29b-41d4-a716-446655440001"; // Dhamodaran's ID for demo
    }
}
