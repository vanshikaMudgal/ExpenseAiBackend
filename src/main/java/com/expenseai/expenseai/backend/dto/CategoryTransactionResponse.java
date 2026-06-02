package com.expenseai.expenseai.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor; /**
 * CategoryTransactionResponse DTO - category-wise transaction summary
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryTransactionResponse {

    private String category;
    private String categoryColor;
    private Double amount;
    private Integer count;
    private Double percentage;
    private String type; // INCOME or EXPENSE
}
