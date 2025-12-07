package com.schmidt.benedikt.payroll_accounting.application.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDto(
        @NotBlank
        String client,
        @NotBlank
        String usrname,
        @NotBlank
        String password
) {
}
