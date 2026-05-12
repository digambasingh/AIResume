package com.digambarsoftwaresolutions.auth.controller;


import com.digambarsoftwaresolutions.auth.dto.requestdto.ChangePasswordRequest;
import com.digambarsoftwaresolutions.auth.dto.requestdto.GoogleAuthRequestDTO;
import com.digambarsoftwaresolutions.auth.dto.requestdto.LoginRequest;
import com.digambarsoftwaresolutions.auth.dto.requestdto.RegisterRequest;
import com.digambarsoftwaresolutions.auth.dto.responsedto.ApiResponse;
import com.digambarsoftwaresolutions.auth.dto.responsedto.AuthResponse;
import com.digambarsoftwaresolutions.auth.entity.SubscriptionPlan;
import com.digambarsoftwaresolutions.auth.entity.UserEntity;
import com.digambarsoftwaresolutions.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Authentication and User Management APIs")
public class AuthController {
    private final AuthService authService;

    @GetMapping("/profile")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<ApiResponse<UserEntity>> getProfile(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(ApiResponse.success("Profile fetched", authService.getUserById(user.getUserId())));
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Registration successful", authService.register(request)));
    }

    @PostMapping("/login")
    @Operation(summary = "Login with email and password")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Login successful", authService.login(request)));
    }
    @PutMapping("/password")
    @Operation(summary = "Change password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@AuthenticationPrincipal UserEntity user, @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(user.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
    }

    @PutMapping("/subscription")
    @Operation(summary = "Update subscription plan")
    public ResponseEntity<ApiResponse<UserEntity>> updateSubscription(@AuthenticationPrincipal UserEntity user, @RequestParam SubscriptionPlan plan) {
        return ResponseEntity.ok(ApiResponse.success("Subscription updated", authService.updateSubscription(user.getUserId(), plan)));
    }

    @PostMapping("/deactivate")
    @Operation(summary = "Deactivate own account")
    public ResponseEntity<ApiResponse<Void>> deactivateAccount(@AuthenticationPrincipal UserEntity user) {
        authService.deactivateAccount(user.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Account deactivated", null));
    }

    @PostMapping("/google")
    public ResponseEntity<ApiResponse<AuthResponse>> googleAuth(
            @Valid @RequestBody GoogleAuthRequestDTO request) {
        return ResponseEntity.ok(ApiResponse.success("Google login successful", authService.googleAuth(request)));
    }


    // --- Internal API for other microservices ---
    @GetMapping("/internal/users/{userId}")
    @Operation(summary = "Get user by ID (internal)")
    public ResponseEntity<UserEntity> getUserById(@PathVariable Long userId) {
        return ResponseEntity.ok(authService.getUserById(userId));
    }

    @GetMapping("/internal/users/email/{email}")
    @Operation(summary = "Get user by email (internal)")
    public ResponseEntity<UserEntity> getUserByEmail(@PathVariable String email) {
        return ResponseEntity.ok(authService.getUserByEmail(email));
    }

}
