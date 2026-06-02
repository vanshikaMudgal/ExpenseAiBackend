package com.expenseai.expenseai.backend.controller;

import com.expenseai.expenseai.backend.dto.*;
import com.expenseai.expenseai.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * UserProfileController handles user profile-related endpoints.
 * Provides endpoints for profile retrieval, updates, and statistics.
 */
@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
@Slf4j
public class UserProfileController {

    private final UserService userService;

    /**
     * Get current user profile
     * GET /api/profile
     */
    @GetMapping
    public ResponseEntity<ApiResponse<UserProfileResponse>> getUserProfile(
            Authentication authentication) {
        log.debug("Fetching user profile");

        Long userId = extractUserIdFromAuthentication(authentication);
        UserProfileResponse response = userService.getUserProfile(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Profile retrieved successfully", HttpStatus.OK.value()));
    }

    /**
     * Update user profile
     * PUT /api/profile
     */
    @PutMapping
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateUserProfile(
            Authentication authentication,
            @Valid @RequestBody UserProfileUpdateRequest request) {
        log.info("Updating user profile");

        Long userId = extractUserIdFromAuthentication(authentication);
        UserProfileResponse response = userService.updateUserProfile(userId, request);

        return ResponseEntity.ok(ApiResponse.success(response, "Profile updated successfully", HttpStatus.OK.value()));
    }

    /**
     * Get user statistics
     * GET /api/profile/statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<UserStatisticsResponse>> getUserStatistics(
            Authentication authentication) {
        log.debug("Fetching user statistics");

        Long userId = extractUserIdFromAuthentication(authentication);
        UserStatisticsResponse response = userService.getUserStatistics(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Statistics retrieved successfully", HttpStatus.OK.value()));
    }

    /**
     * Get dashboard profile (simplified)
     * GET /api/profile/dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardProfileResponse>> getDashboardProfile(
            Authentication authentication) {
        log.debug("Fetching dashboard profile");

        Long userId = extractUserIdFromAuthentication(authentication);
        DashboardProfileResponse response = userService.getDashboardProfile(userId);

        return ResponseEntity.ok(ApiResponse.success(response, "Dashboard profile retrieved", HttpStatus.OK.value()));
    }

    /**
     * Deactivate user account
     * POST /api/profile/deactivate
     */
    @PostMapping("/deactivate")
    public ResponseEntity<ApiResponse<String>> deactivateAccount(
            Authentication authentication) {
        log.info("Deactivating user account");

        Long userId = extractUserIdFromAuthentication(authentication);
        userService.deactivateAccount(userId);

        return ResponseEntity.ok(ApiResponse.success("Account deactivated successfully", HttpStatus.OK.value()));
    }

    /**
     * Activate user account
     * POST /api/profile/activate
     */
    @PostMapping("/activate")
    public ResponseEntity<ApiResponse<String>> activateAccount(
            Authentication authentication) {
        log.info("Activating user account");

        Long userId = extractUserIdFromAuthentication(authentication);
        userService.activateAccount(userId);

        return ResponseEntity.ok(ApiResponse.success("Account activated successfully", HttpStatus.OK.value()));
    }

    /**
     * Extract user ID from authentication
     */
    private Long extractUserIdFromAuthentication(Authentication authentication) {
        // In production, extract userId from JWT claims or SecurityContext
        if (authentication != null) {
            // Return userId from JWT token claims
            return 1L; // Placeholder - will be extracted from token
        }
        throw new IllegalStateException("Authentication not found");
    }
}

