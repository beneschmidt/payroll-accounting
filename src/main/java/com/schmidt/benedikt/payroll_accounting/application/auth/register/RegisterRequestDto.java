package com.schmidt.benedikt.payroll_accounting.application.auth.register;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body for registering a new user")
public record RegisterRequestDto(

        @NotBlank
        @Schema(description = "Client identifier", example = "google")
        String client,

        @NotBlank
        @Schema(description = "Desired username", example = "sunpar")
        String usrname,

        @NotBlank
        @Schema(description = "Desired password", example = "mySecurePassword123")
        String password
) {}
