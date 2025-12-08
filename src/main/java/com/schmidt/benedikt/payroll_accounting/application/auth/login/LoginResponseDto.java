package com.schmidt.benedikt.payroll_accounting.application.auth.login;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response returned after successful login")
public record LoginResponseDto(

        @Schema(description = "Signed JWT access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String accessToken,

        @Schema(description = "Token expiration time in seconds", example = "3600")
        long expiresIn,

        @Schema(description = "Token type, usually 'Bearer'", example = "Bearer")
        String tokenType

) {
}
