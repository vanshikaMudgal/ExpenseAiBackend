package com.expenseai.expenseai.backend.dto;

import com.expenseai.expenseai.backend.enums.TransactionCategory;
import com.expenseai.expenseai.backend.enums.TransactionType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate; /**
 * TransactionFilterRequest DTO for filtering transactions
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionFilterRequest {

    private TransactionType type; // INCOME, EXPENSE
    private TransactionCategory category;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    @Builder.Default
    private Integer page = 0;

    @Builder.Default
    private Integer pageSize = 20;
}
