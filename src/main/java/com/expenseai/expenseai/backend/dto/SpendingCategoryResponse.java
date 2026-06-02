package com.expenseai.expenseai.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor; /**
 * SpendingCategoryResponse DTO - individual category in pie chart
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpendingCategoryResponse {

    private String name;
    private Double amount;
    private Double percentage;
    private String color;
}
