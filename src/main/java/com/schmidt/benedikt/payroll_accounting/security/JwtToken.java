package com.schmidt.benedikt.payroll_accounting.security;

public record JwtToken(String accessToken, long expiresIn, String tokenType) {
}
