package com.expenseai.expenseai.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardProfileResponse {

    private String name;
    private String email;
    private String profileInitial;
    private Long totalTransactions;
    private Double totalSaved;
    private Integer memberSinceMonths;
}
