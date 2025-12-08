package com.schmidt.benedikt.payroll_accounting.application.auth.register;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response returned after successfully registering a new user")
public record RegisterResponseDto(

        @Schema(description = "Generated user ID", example = "42")
        Long id,

        @Schema(description = "Client associated with the user", example = "google")
        String client,

        @Schema(description = "Registered username", example = "sunpar")
        String usrname
) {
}
