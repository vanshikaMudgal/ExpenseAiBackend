package com.expenseai.expenseai.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List; /**
 * ChartDataResponse DTO - generic chart data holder
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChartDataResponse {

    private String chartType; // pie, bar, line, area
    private List<String> labels;
    private List<Double> data;
    private List<String> colors;
}
