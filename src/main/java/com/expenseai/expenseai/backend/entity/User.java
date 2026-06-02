package com.expenseai.expenseai.backend.entity;

import com.expenseai.expenseai.backend.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * User entity represents a registered user in the ExpenseAI application.
 * Manages user authentication credentials, profile information, and role-based access.
 */
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private UserRole role = UserRole.ROLE_USER;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column
    private LocalDateTime lastLoginAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Transaction> transactions = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Budget> budgets = new HashSet<>();

    /**
     * Get total income across all transactions
     */
    public Double getTotalIncome() {
        return transactions.stream()
                .filter(t -> t.getType().name().equals("INCOME"))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Get total expenses across all transactions
     */
    public Double getTotalExpense() {
        return transactions.stream()
                .filter(t -> t.getType().name().equals("EXPENSE"))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Get current balance
     */
    public Double getCurrentBalance() {
        return getTotalIncome() - getTotalExpense();
    }

    /**
     * Get total transaction count
     */
    public Integer getTransactionCount() {
        return transactions.size();
    }
}
