package com.expenseai.expenseai.backend.service;

import com.expenseai.expenseai.backend.dto.*;
import com.expenseai.expenseai.backend.entity.User;
import com.expenseai.expenseai.backend.enums.UserRole;
import com.expenseai.expenseai.backend.exception.DuplicateResourceException;
import com.expenseai.expenseai.backend.exception.ResourceNotFoundException;
import com.expenseai.expenseai.backend.exception.ValidationException;
import com.expenseai.expenseai.backend.repository.UserRepository;
import com.expenseai.expenseai.backend.security.jwt.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * AuthenticationService handles user registration, login, and password management.
 * Uses JWT for token generation and BCrypt for password hashing.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    /**
     * Register new user
     */
    public RegisterResponse registerUser(RegisterRequest request) {
        log.info("Registering new user: {}", request.getEmail());

        // Validate password match
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ValidationException("Passwords do not match");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw DuplicateResourceException.emailAlreadyExists(request.getEmail());
        }

        // Create new user
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.ROLE_USER)
                .active(true)
                .build();

        User savedUser = userRepository.save(user);

        log.info("User registered successfully: {}", savedUser.getEmail());

        return RegisterResponse.builder()
                .userId(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .message("User registered successfully")
                .build();
    }

    /**
     * Authenticate user and generate JWT tokens
     */
    public LoginResponse loginUser(LoginRequest request) {
        log.info("Login attempt for user: {}", request.getEmail());

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            // Get user from database
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> ResourceNotFoundException.userNotFoundByEmail(request.getEmail()));

            // Update last login
            user.setLastLoginAt(LocalDateTime.now());
            userRepository.save(user);

            // Generate tokens
            String accessToken = jwtUtil.generateAccessToken(user.getEmail(), user.getId());
            String refreshToken = jwtUtil.generateRefreshToken(user.getEmail(), user.getId());

            log.info("User logged in successfully: {}", user.getEmail());

            return LoginResponse.builder()
                    .userId(user.getId())
                    .name(user.getName())
                    .email(user.getEmail())
                    .role(user.getRole().name())
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtUtil.getTokenExpirationTime())
                    .build();

        } catch (BadCredentialsException ex) {
            log.warn("Invalid credentials for user: {}", request.getEmail());
            throw new BadCredentialsException("Invalid email or password");
        }
    }

    /**
     * Refresh JWT access token
     */
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        log.info("Refreshing token");

        String refreshToken = request.getRefreshToken();

        if (!jwtUtil.validateToken(refreshToken)) {
            throw new com.expenseai.expenseai.backend.exception.JwtException(
                    "Invalid or expired refresh token"
            );
        }

        String email = jwtUtil.getEmailFromToken(refreshToken);
        Long userId = jwtUtil.getUserIdFromToken(refreshToken);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.userNotFound(userId));

        String newAccessToken = jwtUtil.generateAccessToken(email, userId);
        String newRefreshToken = jwtUtil.generateRefreshToken(email, userId);

        return LoginResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtUtil.getTokenExpirationTime())
                .build();
    }

    /**
     * Change user password
     */
    public void changePassword(Long userId, ChangePasswordRequest request) {
        log.info("Changing password for user: {}", userId);

        // Validate new password match
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new ValidationException("New passwords do not match");
        }

        // Get user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.userNotFound(userId));

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new ValidationException("Current password is incorrect");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        log.info("Password changed successfully for user: {}", user.getEmail());
    }

    /**
     * Logout user (invalidate token on client side)
     */
    public void logoutUser(Long userId) {
        log.info("User logout: {}", userId);
        // Token invalidation is handled on the client side by removing the token
        // If needed, implement token blacklist for server-side invalidation
    }

    /**
     * Validate token
     */
    public Boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }
}

