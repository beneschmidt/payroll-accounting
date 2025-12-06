package com.schmidt.benedikt.payroll_accounting.application.auth;

public record LoginRequest(
        String client,
        String usrname,
        String password
) {
}
