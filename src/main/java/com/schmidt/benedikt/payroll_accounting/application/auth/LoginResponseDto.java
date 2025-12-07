package com.schmidt.benedikt.payroll_accounting.application.auth;

public record LoginResponseDto(String accessToken, long expiresIn, String tokenType) {
}
