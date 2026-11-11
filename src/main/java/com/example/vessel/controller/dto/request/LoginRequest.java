package com.example.vessel.controller.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// DTO for login data
public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
) {
}