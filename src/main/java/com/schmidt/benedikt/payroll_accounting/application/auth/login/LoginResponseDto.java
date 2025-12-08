package com.schmidt.benedikt.payroll_accounting.application.auth.login;

public record LoginResponseDto(String accessToken, long expiresIn, String tokenType) {
}
