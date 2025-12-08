package com.schmidt.benedikt.payroll_accounting.application.auth.login;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body for user login")
public record LoginRequestDto(
        @NotBlank
        @Schema(description = "Client identifier", example = "google")
        String client,

        @NotBlank
        @Schema(description = "Login username", example = "sunpar")
        String usrname,

        @NotBlank
        @Schema(description = "User password", example = "mySecretPass123")
        String password
) {
}
