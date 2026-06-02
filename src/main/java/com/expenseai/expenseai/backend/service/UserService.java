package com.expenseai.expenseai.backend.service;

import com.expenseai.expenseai.backend.dto.DashboardProfileResponse;
import com.expenseai.expenseai.backend.dto.UserProfileResponse;
import com.expenseai.expenseai.backend.dto.UserProfileUpdateRequest;
import com.expenseai.expenseai.backend.dto.UserStatisticsResponse;
import com.expenseai.expenseai.backend.entity.User;
import com.expenseai.expenseai.backend.exception.DuplicateResourceException;
import com.expenseai.expenseai.backend.exception.ResourceNotFoundException;
import com.expenseai.expenseai.backend.repository.UserRepository;
import com.expenseai.expenseai.backend.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * UserService handles user profile and account management.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final AnalyticsService analyticsService;

    /**
     * Get user profile
     */
    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(Long userId) {
        log.debug("Fetching user profile: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->  ResourceNotFoundException.userNotFound(userId));

        return UserProfileResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }

    /**
     * Update user profile
     */
    public UserProfileResponse updateUserProfile(Long userId, UserProfileUpdateRequest request) {
        log.info("Updating user profile: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->  ResourceNotFoundException.userNotFound(userId));

        // Check if new email already exists (if email is being changed)
        if (!user.getEmail().equals(request.getEmail()) &&
                userRepository.existsByEmail(request.getEmail())) {
            throw  DuplicateResourceException.emailAlreadyExists(request.getEmail());
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(user);

        return UserProfileResponse.builder()
                .id(updatedUser.getId())
                .name(updatedUser.getName())
                .email(updatedUser.getEmail())
                .role(updatedUser.getRole().name())
                .createdAt(updatedUser.getCreatedAt())
                .lastLoginAt(updatedUser.getLastLoginAt())
                .build();
    }

    /**
     * Get user statistics
     */
    @Transactional(readOnly = true)
    public UserStatisticsResponse getUserStatistics(Long userId) {
        log.debug("Fetching user statistics: {}", userId);

        return analyticsService.getUserStatistics(userId);
    }

    /**
     * Get dashboard profile (simplified for UI)
     */
    @Transactional(readOnly = true)
    public DashboardProfileResponse getDashboardProfile(Long userId) {
        log.debug("Fetching dashboard profile: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->  ResourceNotFoundException.userNotFound(userId));

        Long totalTransactions = transactionRepository.countByUserId(userId);
        Double totalSaved = user.getCurrentBalance();

        Integer memberMonths = 0;
        if (user.getCreatedAt() != null) {
            memberMonths = (int) ChronoUnit.MONTHS.between(
                    user.getCreatedAt().toLocalDate(),
                    LocalDate.now()
            );
            if (memberMonths < 1) memberMonths = 1;
        }

        return DashboardProfileResponse.builder()
                .name(user.getName())
                .email(user.getEmail())
                .profileInitial(user.getName().substring(0, 1).toUpperCase())
                .totalTransactions(totalTransactions)
                .totalSaved(totalSaved)
                .memberSinceMonths(memberMonths)
                .build();
    }

    /**
     * Deactivate user account
     */
    public void deactivateAccount(Long userId) {
        log.info("Deactivating account for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->  ResourceNotFoundException.userNotFound(userId));

        user.setActive(false);
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);

        log.info("Account deactivated for user: {}", userId);
    }

    /**
     * Activate user account
     */
    public void activateAccount(Long userId) {
        log.info("Activating account for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->  ResourceNotFoundException.userNotFound(userId));

        user.setActive(true);
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);

        log.info("Account activated for user: {}", userId);
    }

    /**
     * Check if user exists
     */
    @Transactional(readOnly = true)
    public Boolean userExists(Long userId) {
        return userRepository.existsById(userId);
    }

    /**
     * Check if email exists
     */
    @Transactional(readOnly = true)
    public Boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }
}