package com.mazhai.content.controller;

import com.mazhai.content.entity.*;
import com.mazhai.content.service.Web3ContentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Web3 Content Management Controller
 * Provides REST APIs for blogs, interactions, chat, and offline operations
 */
@RestController
@RequestMapping("/api/content")
@RequiredArgsConstructor
@Slf4j
public class Web3ContentController {

    private final Web3ContentService contentService;

    @PostMapping("/blogs")
    public ResponseEntity<?> createBlog(@RequestBody ContentBase blog) {
        try {
            blog.setContentType("BLOG");
            ContentBase created = contentService.createContent(blog);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            log.error("Error creating blog", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to create blog: " + e.getMessage()));
        }
    }

    @GetMapping("/blogs")
    public ResponseEntity<List<ContentBase>> getAllBlogs() {
        // Implementation would fetch from database
        return ResponseEntity.ok(List.of());
    }

    @GetMapping("/blogs/{slug}")
    public ResponseEntity<?> getBlogBySlug(@PathVariable String slug) {
        try {
            // Implementation would fetch from database
            return ResponseEntity.ok(new ContentBase());
        } catch (Exception e) {
            log.error("Error fetching blog: {}", slug, e);
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/interactions")
    public ResponseEntity<?> addInteraction(@RequestBody ContentInteraction interaction) {
        try {
            ContentInteraction created = contentService.addInteraction(interaction);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            log.error("Error adding interaction", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to add interaction: " + e.getMessage()));
        }
    }

    @GetMapping("/content/{contentId}/interactions")
    public ResponseEntity<List<ContentInteraction>> getContentInteractions(
            @PathVariable String contentId,
            @RequestParam(required = false) String interactionType) {
        return ResponseEntity.ok(contentService.getContentInteractions(contentId, interactionType));
    }

    @PostMapping("/chat/messages")
    public ResponseEntity<?> sendMessage(@RequestBody ChatMessage message) {
        try {
            ChatMessage sent = contentService.sendMessage(message);
            return ResponseEntity.ok(sent);
        } catch (Exception e) {
            log.error("Error sending message", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to send message: " + e.getMessage()));
        }
    }

    @GetMapping("/chat/rooms/{roomId}/messages")
    public ResponseEntity<List<ChatMessage>> getChatMessages(
            @PathVariable String roomId,
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(contentService.getChatMessages(roomId, limit));
    }

    @GetMapping("/users/{userId}/feed")
    public ResponseEntity<List<ContentBase>> getUserContentFeed(@PathVariable String userId) {
        return ResponseEntity.ok(contentService.getUserContentFeed(userId));
    }

    @PostMapping("/author-reader/relationships")
    public ResponseEntity<?> updateAuthorReaderRelationship(@RequestBody Map<String, String> request) {
        String authorId = request.get("authorId");
        String readerId = request.get("readerId");
        String relationshipType = request.get("relationshipType");
        String status = request.get("status");

        try {
            AuthorReader relationship = contentService.updateAuthorReaderRelationship(
                    authorId, readerId, relationshipType, status);
            return ResponseEntity.ok(relationship);
        } catch (Exception e) {
            log.error("Error updating author-reader relationship", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to update relationship: " + e.getMessage()));
        }
    }

    @PostMapping("/offline-queue/process")
    public ResponseEntity<?> processOfflineQueue() {
        try {
            contentService.processOfflineQueue();
            return ResponseEntity.ok(Map.of("message", "Offline queue processed successfully"));
        } catch (Exception e) {
            log.error("Error processing offline queue", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to process offline queue: " + e.getMessage()));
        }
    }

    @PostMapping("/initialize")
    public ResponseEntity<?> initializeSampleBlogs() {
        try {
            contentService.initializeSampleBlogs();
            return ResponseEntity.ok(Map.of("message", "Sample blogs initialized successfully"));
        } catch (Exception e) {
            log.error("Error initializing sample blogs", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to initialize sample blogs: " + e.getMessage()));
        }
    }

    // Helper methods for missing service methods
    private List<ContentBase> getAllBlogs() {
        // Implementation would fetch all blogs from database
        return List.of();
    }

    private ContentBase getBlogBySlug(String slug) {
        // Implementation would fetch blog by slug from database
        return new ContentBase();
    }
}
