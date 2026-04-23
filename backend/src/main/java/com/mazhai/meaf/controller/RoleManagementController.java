package com.mazhai.meaf.controller;

import com.mazhai.meaf.entity.RoleMaster;
import com.mazhai.meaf.entity.RoleEntitlement;
import com.mazhai.meaf.entity.RoleMenu;
import com.mazhai.meaf.service.RoleBasedAccessControlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Role Management Controller
 * Provides REST APIs for managing roles, entitlements, and menus
 */
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Slf4j
public class RoleManagementController {

    private final RoleBasedAccessControlService roleService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    @PostMapping
    public ResponseEntity<?> createRole(@RequestBody RoleMaster role) {
        try {
            roleService.createRole(role);
            return ResponseEntity.ok(Map.of("message", "Role created successfully"));
        } catch (Exception e) {
            log.error("Error creating role", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to create role: " + e.getMessage()));
        }
    }

    @PostMapping("/{roleSlug}/entitlements")
    public ResponseEntity<?> addEntitlementToRole(@PathVariable String roleSlug, @RequestBody RoleEntitlement entitlement) {
        try {
            roleService.addEntitlementToRole(roleSlug, entitlement);
            return ResponseEntity.ok(Map.of("message", "Entitlement added successfully"));
        } catch (Exception e) {
            log.error("Error adding entitlement to role", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to add entitlement: " + e.getMessage()));
        }
    }

    @PostMapping("/{roleSlug}/menus")
    public ResponseEntity<?> addMenuToRole(@PathVariable String roleSlug, @RequestBody RoleMenu menu) {
        try {
            roleService.addMenuToRole(roleSlug, menu);
            return ResponseEntity.ok(Map.of("message", "Menu added successfully"));
        } catch (Exception e) {
            log.error("Error adding menu to role", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to add menu: " + e.getMessage()));
        }
    }

    @PostMapping("/assign")
    public ResponseEntity<?> assignRoleToUser(@RequestBody Map<String, String> request) {
        String userId = request.get("userId");
        String roleSlug = request.get("roleSlug");
        String assignedBy = request.get("assignedBy");
        String reason = request.get("reason");

        try {
            roleService.assignRoleToUser(userId, roleSlug, assignedBy, reason);
            return ResponseEntity.ok(Map.of("message", "Role assigned successfully"));
        } catch (Exception e) {
            log.error("Error assigning role to user", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to assign role: " + e.getMessage()));
        }
    }

    @DeleteMapping("/unassign")
    public ResponseEntity<?> removeRoleFromUser(@RequestBody Map<String, String> request) {
        String userId = request.get("userId");
        String roleSlug = request.get("roleSlug");

        try {
            roleService.removeRoleFromUser(userId, roleSlug);
            return ResponseEntity.ok(Map.of("message", "Role removed successfully"));
        } catch (Exception e) {
            log.error("Error removing role from user", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to remove role: " + e.getMessage()));
        }
    }

    @GetMapping("/users/{userId}/menus")
    public ResponseEntity<List<Map<String, Object>>> getUserMenus(@PathVariable String userId) {
        return ResponseEntity.ok(roleService.getUserMenus(userId));
    }

    @GetMapping("/users/{userId}/entitlements/{entitlementKey}")
    public ResponseEntity<?> checkUserEntitlement(@PathVariable String userId, @PathVariable String entitlementKey) {
        boolean hasEntitlement = roleService.hasEntitlement(userId, entitlementKey);
        return ResponseEntity.ok(Map.of("hasEntitlement", hasEntitlement));
    }

    @PostMapping("/initialize")
    public ResponseEntity<?> initializeRoles() {
        try {
            roleService.initializeRoles();
            return ResponseEntity.ok(Map.of("message", "Roles initialized successfully"));
        } catch (Exception e) {
            log.error("Error initializing roles", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to initialize roles: " + e.getMessage()));
        }
    }
}
