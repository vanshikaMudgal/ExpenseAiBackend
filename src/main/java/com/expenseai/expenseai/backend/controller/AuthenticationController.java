package com.expenseai.expenseai.backend.controller;

import com.expenseai.expenseai.backend.dto.*;
import com.expenseai.expenseai.backend.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * AuthenticationController handles authentication-related endpoints.
 * Provides endpoints for user registration, login, token refresh, and logout.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    /**
     * User registration endpoint
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Registration request for email: {}", request.getEmail());

        RegisterResponse response = authenticationService.registerUser(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "User registered successfully", HttpStatus.CREATED.value()));
    }

    /**
     * User login endpoint
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login request for email: {}", request.getEmail());

        LoginResponse response = authenticationService.loginUser(request);

        return ResponseEntity.ok(ApiResponse.success(response, "Login successful", HttpStatus.OK.value()));
    }

    /**
     * Refresh JWT token endpoint
     * POST /api/auth/refresh-token
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("Token refresh request");

        LoginResponse response = authenticationService.refreshToken(request);

        return ResponseEntity.ok(ApiResponse.success(response, "Token refreshed successfully", HttpStatus.OK.value()));
    }

    /**
     * Change password endpoint
     * POST /api/auth/change-password
     * Requires authentication
     */
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        log.info("Change password request for user");

        Long userId = extractUserIdFromAuthentication(authentication);
        authenticationService.changePassword(userId, request);

        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", HttpStatus.OK.value()));
    }

    /**
     * Logout endpoint
     * POST /api/auth/logout
     * Requires authentication
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(Authentication authentication) {
        log.info("Logout request for user");

        Long userId = extractUserIdFromAuthentication(authentication);
        authenticationService.logoutUser(userId);

        return ResponseEntity.ok(ApiResponse.success("Logged out successfully", HttpStatus.OK.value()));
    }

    /**
     * Validate token endpoint
     * GET /api/auth/validate
     */
    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<String>> validateToken(@RequestParam String token) {
        log.debug("Token validation request");

        Boolean isValid = authenticationService.validateToken(token);

        if (isValid) {
            return ResponseEntity.ok(ApiResponse.success("Token is valid", HttpStatus.OK.value()));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Token is invalid or expired", HttpStatus.UNAUTHORIZED.value()));
        }
    }

    /**
     * Health check endpoint
     * GET /api/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("API is running", HttpStatus.OK.value()));
    }

    /**
     * Extract user ID from authentication
     */
    private Long extractUserIdFromAuthentication(Authentication authentication) {
        // The user ID would be extracted from JWT token
        // For now, returning a placeholder - will be populated from SecurityContext
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            // In production, extract userId from JWT claims
            return 1L; // Placeholder
        }
        throw new IllegalStateException("Authentication not found");
    }
}
