package com.expenseai.expenseai.backend.entity;

import com.expenseai.expenseai.backend.enums.TransactionCategory;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * Budget entity represents a budget allocation for a specific category and month.
 * Tracks the limit amount, spent amount, and calculates remaining balance.
 */
@Entity
@Table(name = "budgets", indexes = {
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_category", columnList = "category"),
        @Index(name = "idx_budget_month", columnList = "budget_month")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionCategory category;

    @Column(nullable = false)
    private Double limitAmount;

    @Column(nullable = false)
    @Builder.Default
    private Double spentAmount = 0.0;

    @Column(name = "budget_month", nullable = false, length = 7)
    private String yearMonth;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Get remaining budget amount
     */
    public Double getRemainingAmount() {
        Double remaining = limitAmount - spentAmount;
        return remaining < 0 ? 0 : remaining;
    }

    /**
     * Get spent percentage
     */
    public Double getSpentPercentage() {
        if (limitAmount == 0) return 0.0;
        double percentage = (spentAmount / limitAmount) * 100;
        return percentage > 100 ? 100.0 : percentage;
    }

    /**
     * Check if budget is exceeded
     */
    public Boolean isExceeded() {
        return spentAmount > limitAmount;
    }

    /**
     * Check if budget is in alert (80% or more)
     */
    public Boolean isInAlert() {
        return getSpentPercentage() >= 80;
    }

    /**
     * Get category display name
     */
    public String getCategoryDisplayName() {
        return this.category.getDisplayName();
    }

    /**
     * Create budget for current month
     */
    public static String getCurrentYearMonth() {
        return YearMonth.now().toString();
    }
}
