package com.mazhai.blog.service;

import com.mazhai.content.entity.ContentBase;
import com.mazhai.content.entity.ContentInteraction;
import com.mazhai.meaf.entity.UserMaster;
import com.mazhai.meaf.service.MeafGovernanceService;
import com.mazhai.meaf.service.RoleBasedAccessControlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Blog Microservice - MEAF Integrated Blog Service
 * Handles tier-based access control and blog operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BlogMicroservice {

    private final MeafGovernanceService meafGovernanceService;
    private final RoleBasedAccessControlService rbacService;

    /**
     * Get blog by slug with MEAF access control
     */
    public BlogAccessResult getBlogBySlug(String slug, String userId) {
        log.info("Fetching blog: {} for user: {} with MEAF access control", slug, userId);
        
        try {
            // Get user tier and permissions
            UserMaster user = meafGovernanceService.getUserById(userId);
            String userTier = user.getCurrentTier().getSlug();
            
            // Check if user can view blogs
            if (!canViewBlogs(userTier)) {
                return BlogAccessResult.denied("Your current tier does not allow blog viewing");
            }
            
            // Fetch blog content
            Optional<ContentBase> blogOpt = fetchBlogFromDatabase(slug);
            if (blogOpt.isEmpty()) {
                return BlogAccessResult.notFound("Blog not found");
            }
            
            ContentBase blog = blogOpt.get();
            
            // Apply tier-based modifications
            BlogContentResponse response = new BlogContentResponse();
            response.setBlog(blog);
            response.setShowAds(shouldShowAds(userTier));
            response.setCanEdit(canEditBlog(userTier, userId, blog));
            response.setCanComment(canComment(userTier));
            response.setCanShare(canShare(userTier));
            
            return BlogAccessResult.success(response);
            
        } catch (Exception e) {
            log.error("Error fetching blog with MEAF access control", e);
            return BlogAccessResult.error("Failed to fetch blog: " + e.getMessage());
        }
    }

    /**
     * Create blog with MEAF authorization
     */
    public BlogOperationResult createBlog(ContentBase blog, String userId) {
        log.info("Creating blog for user: {} with MEAF authorization", userId);
        
        try {
            // Check if user can create blogs
            if (!canCreateBlogs(userId)) {
                return BlogOperationResult.denied("Your current tier does not allow blog creation");
            }
            
            // Set blog metadata
            blog.setAuthorId(userId);
            blog.setContentType("BLOG");
            blog.setStatus("PUBLISHED");
            blog.setIsWeb3(true);
            blog.setSyncStatus("SYNCED");
            
            // Save to database
            ContentBase savedBlog = saveBlogToDatabase(blog);
            
            return BlogOperationResult.success(savedBlog);
            
        } catch (Exception e) {
            log.error("Error creating blog with MEAF authorization", e);
            return BlogOperationResult.error("Failed to create blog: " + e.getMessage());
        }
    }

    /**
     * Get all published blogs with tier-based filtering
     */
    public BlogListResult getAllBlogs(String userId) {
        log.info("Fetching all blogs for user: {} with tier-based filtering", userId);
        
        try {
            UserMaster user = meafGovernanceService.getUserById(userId);
            String userTier = user.getCurrentTier().getSlug();
            
            if (!canViewBlogs(userTier)) {
                return BlogListResult.denied("Your current tier does not allow blog viewing");
            }
            
            List<ContentBase> blogs = fetchAllBlogsFromDatabase();
            
            // Apply tier-based filtering
            BlogListResponse response = new BlogListResponse();
            response.setBlogs(blogs);
            response.setShowAds(shouldShowAds(userTier));
            response.setCanCreate(canCreateBlogs(userId));
            
            return BlogListResult.success(response);
            
        } catch (Exception e) {
            log.error("Error fetching blogs with tier-based filtering", e);
            return BlogListResult.error("Failed to fetch blogs: " + e.getMessage());
        }
    }

    /**
     * Add interaction with MEAF validation
     */
    public BlogOperationResult addInteraction(String blogId, String interactionType, 
                                             String content, String userId) {
        log.info("Adding interaction: {} to blog: {} for user: {}", interactionType, blogId, userId);
        
        try {
            UserMaster user = meafGovernanceService.getUserById(userId);
            String userTier = user.getCurrentTier().getSlug();
            
            // Validate interaction permissions
            if (!canInteract(userTier, interactionType)) {
                return BlogOperationResult.denied("Your current tier does not allow this interaction");
            }
            
            // Create interaction
            ContentInteraction interaction = new ContentInteraction();
            interaction.setContentId(blogId);
            interaction.setUserId(userId);
            interaction.setInteractionType(interactionType);
            interaction.setInteractionContent(content);
            interaction.setIsActive(true);
            interaction.setIsWeb3(true);
            interaction.setSyncStatus("SYNCED");
            
            // Save interaction
            ContentInteraction saved = saveInteractionToDatabase(interaction);
            
            return BlogOperationResult.success(saved);
            
        } catch (Exception e) {
            log.error("Error adding interaction with MEAF validation", e);
            return BlogOperationResult.error("Failed to add interaction: " + e.getMessage());
        }
    }

    // MEAF Access Control Methods
    
    private boolean canViewBlogs(String userTier) {
        return switch (userTier) {
            case "FREE", "PREMIUM", "AUTHOR", "ADMIN" -> true;
            default -> false;
        };
    }

    private boolean canCreateBlogs(String userId) {
        try {
            // Check if user has AUTHOR role or higher
            return rbacService.hasRole(userId, "AUTHOR") || 
                   rbacService.hasRole(userId, "ADMIN") ||
                   meafGovernanceService.getUserTier(userId).equals("PREMIUM");
        } catch (Exception e) {
            log.error("Error checking blog creation permissions", e);
            return false;
        }
    }

    private boolean canEditBlog(String userTier, String userId, ContentBase blog) {
        // Authors can edit their own blogs, admins can edit any blog
        return (userTier.equals("PREMIUM") || userTier.equals("AUTHOR")) && 
               blog.getAuthorId().equals(userId) ||
               rbacService.hasRole(userId, "ADMIN");
    }

    private boolean canComment(String userTier) {
        return switch (userTier) {
            case "FREE", "PREMIUM", "AUTHOR", "ADMIN" -> true;
            default -> false;
        };
    }

    private boolean canShare(String userTier) {
        return switch (userTier) {
            case "FREE", "PREMIUM", "AUTHOR", "ADMIN" -> true;
            default -> false;
        };
    }

    private boolean canInteract(String userTier, String interactionType) {
        return switch (userTier) {
            case "FREE" -> "LIKE".equals(interactionType) || "SHARE".equals(interactionType);
            case "PREMIUM", "AUTHOR", "ADMIN" -> true; // All interactions allowed
            default -> false;
        };
    }

    private boolean shouldShowAds(String userTier) {
        return "FREE".equals(userTier);
    }

    // Database Integration Methods (would be implemented with proper repositories)
    
    private Optional<ContentBase> fetchBlogFromDatabase(String slug) {
        // Implementation would use contentBaseRepository.findBySlugAndStatus(slug, "PUBLISHED")
        // For demo, return Java 21 Loom blog
        if ("java-21-loom".equals(slug)) {
            return Optional.of(createJava21LoomBlog());
        }
        return Optional.empty();
    }

    private List<ContentBase> fetchAllBlogsFromDatabase() {
        // Implementation would use contentBaseRepository.findByStatusOrderByPublishedAtDesc("PUBLISHED")
        return List.of(createJava21LoomBlog());
    }

    private ContentBase saveBlogToDatabase(ContentBase blog) {
        // Implementation would use contentBaseRepository.save(blog)
        return blog;
    }

    private ContentInteraction saveInteractionToDatabase(ContentInteraction interaction) {
        // Implementation would use contentInteractionRepository.save(interaction)
        return interaction;
    }

    private ContentBase createJava21LoomBlog() {
        // Return the existing Java 21 Loom blog
        ContentBase blog = new ContentBase();
        blog.setContentId("750e8400-e29b-41d4-a716-446655440002");
        blog.setSlug("java-21-loom");
        blog.setTitle("Java 21 Loom: Revolutionizing Concurrency in Java");
        blog.setContentType("BLOG");
        blog.setStatus("PUBLISHED");
        blog.setAuthorId("550e8400-e29b-41d4-a716-446655440001");
        blog.setExcerpt("Discover how Java 21's Project Loom introduces virtual threads...");
        // ... set other properties
        return blog;
    }

    // Result Classes
    
    public static class BlogAccessResult {
        private final boolean success;
        private final String message;
        private final BlogContentResponse data;
        
        private BlogAccessResult(boolean success, String message, BlogContentResponse data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
        
        public static BlogAccessResult success(BlogContentResponse data) {
            return new BlogAccessResult(true, "Success", data);
        }
        
        public static BlogAccessResult denied(String message) {
            return new BlogAccessResult(false, message, null);
        }
        
        public static BlogAccessResult notFound(String message) {
            return new BlogAccessResult(false, message, null);
        }
        
        public static BlogAccessResult error(String message) {
            return new BlogAccessResult(false, message, null);
        }
        
        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public BlogContentResponse getData() { return data; }
    }

    public static class BlogOperationResult {
        private final boolean success;
        private final String message;
        private final Object data;
        
        private BlogOperationResult(boolean success, String message, Object data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
        
        public static BlogOperationResult success(Object data) {
            return new BlogOperationResult(true, "Success", data);
        }
        
        public static BlogOperationResult denied(String message) {
            return new BlogOperationResult(false, message, null);
        }
        
        public static BlogOperationResult error(String message) {
            return new BlogOperationResult(false, message, null);
        }
        
        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Object getData() { return data; }
    }

    public static class BlogListResult {
        private final boolean success;
        private final String message;
        private final BlogListResponse data;
        
        private BlogListResult(boolean success, String message, BlogListResponse data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
        
        public static BlogListResult success(BlogListResponse data) {
            return new BlogListResult(true, "Success", data);
        }
        
        public static BlogListResult denied(String message) {
            return new BlogListResult(false, message, null);
        }
        
        public static BlogListResult error(String message) {
            return new BlogListResult(false, message, null);
        }
        
        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public BlogListResponse getData() { return data; }
    }

    public static class BlogContentResponse {
        private ContentBase blog;
        private boolean showAds;
        private boolean canEdit;
        private boolean canComment;
        private boolean canShare;
        
        // Getters and Setters
        public ContentBase getBlog() { return blog; }
        public void setBlog(ContentBase blog) { this.blog = blog; }
        public boolean isShowAds() { return showAds; }
        public void setShowAds(boolean showAds) { this.showAds = showAds; }
        public boolean isCanEdit() { return canEdit; }
        public void setCanEdit(boolean canEdit) { this.canEdit = canEdit; }
        public boolean isCanComment() { return canComment; }
        public void setCanComment(boolean canComment) { this.canComment = canComment; }
        public boolean isCanShare() { return canShare; }
        public void setCanShare(boolean canShare) { this.canShare = canShare; }
    }

    public static class BlogListResponse {
        private List<ContentBase> blogs;
        private boolean showAds;
        private boolean canCreate;
        
        // Getters and Setters
        public List<ContentBase> getBlogs() { return blogs; }
        public void setBlogs(List<ContentBase> blogs) { this.blogs = blogs; }
        public boolean isShowAds() { return showAds; }
        public void setShowAds(boolean showAds) { this.showAds = showAds; }
        public boolean isCanCreate() { return canCreate; }
        public void setCanCreate(boolean canCreate) { this.canCreate = canCreate; }
    }
}
