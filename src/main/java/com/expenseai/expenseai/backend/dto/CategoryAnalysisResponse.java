package com.expenseai.expenseai.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor; /**
 * CategoryAnalysisResponse DTO - detailed category analysis
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryAnalysisResponse {

    private String category;
    private String categoryColor;
    private Double thisMonth;
    private Double lastMonth;
    private Double average;
    private Double percentageChange;
    private String trend; // UP, DOWN, STABLE
}
