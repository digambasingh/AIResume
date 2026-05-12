package com.digambarsoftwaresolutions.auth.controller;


import com.digambarsoftwaresolutions.auth.dto.responsedto.ApiResponse;
import com.digambarsoftwaresolutions.auth.entity.SubscriptionPlan;
import com.digambarsoftwaresolutions.auth.entity.UserEntity;
import com.digambarsoftwaresolutions.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin User Management APIs")
public class AdminController {

    private final AuthService authService;

    @GetMapping("/users")
    @Operation(summary = "Get all users")
    public ResponseEntity<ApiResponse<List<UserEntity>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(authService.getAllUsers()));
    }

    @PutMapping("/users/{userId}/subscription")
    @Operation(summary = "Update user subscription plan")
    public ResponseEntity<ApiResponse<UserEntity>> updateSubscription(@PathVariable Long userId, @RequestParam SubscriptionPlan plan) {
        return ResponseEntity.ok(ApiResponse.success(authService.updateSubscription(userId, plan)));
    }

    @PutMapping("/users/{userId}/reactivate")
    @Operation(summary = "Reactivate a user")
    public ResponseEntity<ApiResponse<Void>> reactivateUser(@PathVariable Long userId) {
        authService.reactivateUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User reactivated", null));
    }

    @DeleteMapping("/users/{userId}")
    @Operation(summary = "Delete a user")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long userId) {
        authService.deleteUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User deleted", null));
    }

    @GetMapping("/analytics")
    @Operation(summary = "Get platform analytics overview")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAnalytics() {
        List<UserEntity> users = authService.getAllUsers();
        long freeUsers    = users.stream().filter(u -> u.getSubscription() == SubscriptionPlan.FREE).count();
        long premiumUsers = users.stream().filter(u -> u.getSubscription() == SubscriptionPlan.PREMIUM).count();

        Map<String, Object> analytics = new LinkedHashMap<>();
        analytics.put("totalUsers",    (long) users.size());
        analytics.put("freeUsers",     freeUsers);
        analytics.put("premiumUsers",  premiumUsers);
        analytics.put("publicResumes", 0);  // populated by resume-service in future
        analytics.put("totalAiCalls",  0);  // populated by ai-content-service in future
        analytics.put("totalExports",  0);  // populated by resume-service in future
        return ResponseEntity.ok(ApiResponse.success(analytics));
    }



    @PostMapping("/broadcast")
    @Operation(summary = "Send broadcast notification")
    public ResponseEntity<ApiResponse<Void>> broadcast(@RequestBody Map<String, String> request) {
        return ResponseEntity.ok(ApiResponse.success("Broadcast sent", null));
    }
}
