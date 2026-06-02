package com.expenseai.expenseai.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {

    private Long userId;
    private String name;
    private String email;
    private String role;
    private String accessToken;
    private String refreshToken;
    private String tokenType;

    @Builder.Default
    private Long expiresIn = 86400000L; // 24 hours in milliseconds
}
