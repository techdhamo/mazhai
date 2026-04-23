package com.mazhai.meaf.service;

import com.mazhai.meaf.entity.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Extensible Role-Based Access Control Service
 * Manages roles, entitlements, menus, and dynamic access control
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RoleBasedAccessControlService {

    private final Map<String, List<RoleEntitlement>> entitlementCache = new HashMap<>();
    private final Map<String, List<RoleMenu>> menuCache = new HashMap<>();

    /**
     * Initialize all roles and their entitlements
     */
    public void initializeRoles() {
        log.info("Initializing extensible role-based access control system");
        
        // Initialize subscription tiers
        initializeSubscriptionRoles();
        
        // Initialize functional roles
        initializeFunctionalRoles();
        
        // Initialize system roles
        initializeSystemRoles();
        
        log.info("Role-based access control system initialized successfully");
    }

    /**
     * Check if user has specific entitlement
     */
    public boolean hasEntitlement(String userId, String entitlementKey) {
        List<String> userRoles = getUserRoles(userId);
        
        return userRoles.stream()
            .anyMatch(role -> hasRoleEntitlement(role, entitlementKey));
    }

    /**
     * Get user's accessible menu items
     */
    public List<Map<String, Object>> getUserMenus(String userId) {
        List<String> userRoles = getUserRoles(userId);
        Set<Map<String, Object>> allMenus = new LinkedHashSet<>();
        
        for (String role : userRoles) {
            allMenus.addAll(getRoleMenus(role));
        }
        
        return new ArrayList<>(allMenus);
    }

    /**
     * Assign role to user
     */
    public void assignRoleToUser(String userId, String roleSlug, String assignedBy, String reason) {
        log.info("Assigning role {} to user {} by {}", roleSlug, userId, assignedBy);
        
        // Implementation would create UserRole entity
        // Clear caches for the user
        clearUserCache(userId);
    }

    /**
     * Remove role from user
     */
    public void removeRoleFromUser(String userId, String roleSlug) {
        log.info("Removing role {} from user {}", roleSlug, userId);
        
        // Implementation would delete UserRole entity
        // Clear caches for the user
        clearUserCache(userId);
    }

    /**
     * Create new role
     */
    public void createRole(RoleMaster role) {
        log.info("Creating new role: {}", role.getSlug());
        
        // Implementation would save RoleMaster entity
        // Clear relevant caches
        clearRoleCache(role.getSlug());
    }

    /**
     * Add entitlement to role
     */
    public void addEntitlementToRole(String roleSlug, RoleEntitlement entitlement) {
        log.info("Adding entitlement {} to role {}", entitlement.getEntitlementKey(), roleSlug);
        
        // Implementation would save RoleEntitlement entity
        // Clear entitlement cache for the role
        clearEntitlementCache(roleSlug);
    }

    /**
     * Add menu to role
     */
    public void addMenuToRole(String roleSlug, RoleMenu menu) {
        log.info("Adding menu {} to role {}", menu.getMenuKey(), roleSlug);
        
        // Implementation would save RoleMenu entity
        // Clear menu cache for the role
        clearMenuCache(roleSlug);
    }

    /**
     * Get all available roles
     */
    public List<Map<String, Object>> getAllRoles() {
        // Implementation would fetch from database
        return Arrays.asList(
            createRoleInfo("GUEST", "Guest", "SUBSCRIPTION", 1),
            createRoleInfo("FREE", "Free", "SUBSCRIPTION", 2),
            createRoleInfo("PRO", "Professional", "SUBSCRIPTION", 3),
            createRoleInfo("AUTHOR", "Author", "FUNCTIONAL", 5),
            createRoleInfo("BOT", "Bot", "FUNCTIONAL", 4),
            createRoleInfo("ADMIN", "Administrator", "SYSTEM", 10),
            createRoleInfo("TUTOR", "Tutor", "FUNCTIONAL", 6),
            createRoleInfo("SEEKER", "Seeker", "FUNCTIONAL", 3)
        );
    }

    // Private helper methods
    private void initializeSubscriptionRoles() {
        log.info("Initializing subscription roles");
        
        // GUEST role
        createRoleWithEntitlements("GUEST", "Guest", "SUBSCRIPTION", 1, 100,
            Arrays.asList(
                "tools.view", "tools.generate-basic",
                "tutorials.view-basic", "tutorials.browse",
                "ai.basic-generation", "ai.limited-requests",
                "user.login", "user.register"
            ),
            Arrays.asList(
                "tools", "tutorials", "user"
            )
        );
        
        // FREE role
        createRoleWithEntitlements("FREE", "Free", "SUBSCRIPTION", 2, 1000,
            Arrays.asList(
                "tools.view", "tools.generate", "tools.export", "tools.bookmark",
                "tutorials.view-all", "tutorials.browse", "tutorials.search", "tutorials.bookmark", "tutorials.generate-simple",
                "ai.advanced-generation", "ai.standard-requests", "ai.code-explanation",
                "user.login", "user.register", "user.profile", "user.settings"
            ),
            Arrays.asList(
                "tools", "tutorials", "ai", "user"
            )
        );
        
        // PRO role
        createRoleWithEntitlements("PRO", "Professional", "SUBSCRIPTION", 3, 10000,
            Arrays.asList(
                "tools.view", "tools.generate", "tools.export", "tools.bookmark", "tools.advanced", "tools.unlimited",
                "tutorials.view-all", "tutorials.browse", "tutorials.search", "tutorials.bookmark", "tutorials.generate-advanced", "tutorials.create", "tutorials.manage",
                "ai.unlimited-generation", "ai.priority-processing", "ai.custom-models", "ai.batch-processing",
                "user.login", "user.register", "user.profile", "user.settings", "user.analytics", "user.api-access"
            ),
            Arrays.asList(
                "tools", "tutorials", "ai", "user", "analytics"
            )
        );
    }

    private void initializeFunctionalRoles() {
        log.info("Initializing functional roles");
        
        // AUTHOR role
        createRoleWithEntitlements("AUTHOR", "Author", "FUNCTIONAL", 5, 5000,
            Arrays.asList(
                "tutorials.create", "tutorials.edit", "tutorials.publish", "tutorials.manage-own",
                "tutorials.view-all", "tutorials.browse", "tutorials.search",
                "content.create", "content.edit", "content.publish",
                "user.login", "user.register", "user.profile", "user.settings"
            ),
            Arrays.asList(
                "tutorials", "author-dashboard", "content", "user"
            )
        );
        
        // BOT role
        createRoleWithEntitlements("BOT", "Bot", "FUNCTIONAL", 4, 20000,
            Arrays.asList(
                "api.access", "api.generate", "api.process",
                "tutorials.view-all", "tutorials.browse",
                "tools.view", "tools.generate",
                "system.automated", "system.batch"
            ),
            Arrays.asList(
                "api", "tools", "tutorials", "bot-dashboard"
            )
        );
        
        // TUTOR role
        createRoleWithEntitlements("TUTOR", "Tutor", "FUNCTIONAL", 6, 3000,
            Arrays.asList(
                "tutorials.create", "tutorials.edit", "tutorials.publish", "tutorials.manage-all",
                "tutorials.view-all", "tutorials.browse", "tutorials.search",
                "students.manage", "courses.create", "courses.manage",
                "user.login", "user.register", "user.profile", "user.settings"
            ),
            Arrays.asList(
                "tutorials", "tutor-dashboard", "students", "courses", "user"
            )
        );
        
        // SEEKER role
        createRoleWithEntitlements("SEEKER", "Seeker", "FUNCTIONAL", 3, 2000,
            Arrays.asList(
                "tutorials.view-all", "tutorials.browse", "tutorials.search", "tutorials.bookmark", "tutorials.enroll",
                "courses.view", "courses.enroll", "courses.progress",
                "tools.view", "tools.generate-basic",
                "user.login", "user.register", "user.profile", "user.settings"
            ),
            Arrays.asList(
                "tutorials", "courses", "tools", "learning-dashboard", "user"
            )
        );
    }

    private void initializeSystemRoles() {
        log.info("Initializing system roles");
        
        // ADMIN role
        createRoleWithEntitlements("ADMIN", "Administrator", "SYSTEM", 10, 50000,
            Arrays.asList(
                "system.admin", "system.manage", "system.audit",
                "users.manage", "roles.manage", "entitlements.manage",
                "tools.admin", "tutorials.admin", "ai.admin",
                "content.moderate", "analytics.view", "logs.view"
            ),
            Arrays.asList(
                "admin-dashboard", "users", "roles", "entitlements", "tools", "tutorials", "ai", "analytics", "logs"
            )
        );
    }

    private void createRoleWithEntitlements(String slug, String name, String type, int level, int maxRequests, 
                                          List<String> entitlements, List<String> menus) {
        // Implementation would create RoleMaster, RoleEntitlement, and RoleMenu entities
        log.debug("Creating role {} with {} entitlements and {} menus", slug, entitlements.size(), menus.size());
    }

    private List<String> getUserRoles(String userId) {
        // Implementation would fetch from UserRole entities
        // Default to GUEST for demo
        return Arrays.asList("GUEST");
    }

    private boolean hasRoleEntitlement(String roleSlug, String entitlementKey) {
        List<RoleEntitlement> entitlements = entitlementCache.computeIfAbsent(roleSlug, k -> {
            // Implementation would fetch from RoleEntitlement entities
            return new ArrayList<>();
        });
        
        return entitlements.stream()
            .anyMatch(ent -> ent.getEntitlementKey().equals(entitlementKey) && ent.getIsGranted() && ent.getIsActive());
    }

    private List<Map<String, Object>> getRoleMenus(String roleSlug) {
        List<RoleMenu> menus = menuCache.computeIfAbsent(roleSlug, k -> {
            // Implementation would fetch from RoleMenu entities
            return new ArrayList<>();
        });
        
        return menus.stream()
            .filter(menu -> menu.getIsVisible() && menu.getIsActive())
            .sorted(Comparator.comparing(RoleMenu::getMenuOrder))
            .map(this::convertMenuToMap)
            .collect(Collectors.toList());
    }

    private Map<String, Object> convertMenuToMap(RoleMenu menu) {
        Map<String, Object> menuMap = new HashMap<>();
        menuMap.put("key", menu.getMenuKey());
        menuMap.put("name", menu.getMenuName());
        menuMap.put("description", menu.getMenuDescription());
        menuMap.put("type", menu.getMenuType());
        menuMap.put("parent", menu.getParentMenuKey());
        menuMap.put("path", menu.getMenuPath());
        menuMap.put("icon", menu.getMenuIcon());
        menuMap.put("order", menu.getMenuOrder());
        return menuMap;
    }

    private Map<String, Object> createRoleInfo(String slug, String name, String type, int level) {
        Map<String, Object> roleInfo = new HashMap<>();
        roleInfo.put("slug", slug);
        roleInfo.put("name", name);
        roleInfo.put("type", type);
        roleInfo.put("level", level);
        return roleInfo;
    }

    private void clearUserCache(String userId) {
        // Implementation would clear user-specific caches
    }

    private void clearRoleCache(String roleSlug) {
        entitlementCache.remove(roleSlug);
        menuCache.remove(roleSlug);
    }

    private void clearEntitlementCache(String roleSlug) {
        entitlementCache.remove(roleSlug);
    }

    private void clearMenuCache(String roleSlug) {
        menuCache.remove(roleSlug);
    }
}
