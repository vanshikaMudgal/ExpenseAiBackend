package com.expenseai.expenseai.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate; /**
 * RecentTransactionResponse DTO - optimized for UI dashboard
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecentTransactionResponse {

    private Long id;
    private String title;
    private Double amount;
    private String category;
    private String type;
    private String categoryColor;
    private LocalDate transactionDate;
}
