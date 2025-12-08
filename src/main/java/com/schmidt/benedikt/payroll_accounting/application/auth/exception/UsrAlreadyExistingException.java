package com.schmidt.benedikt.payroll_accounting.application.auth.exception;

public class UsrAlreadyExistingException extends RuntimeException {
    public UsrAlreadyExistingException() {
        super("A user with this username already exists");
    }
}
