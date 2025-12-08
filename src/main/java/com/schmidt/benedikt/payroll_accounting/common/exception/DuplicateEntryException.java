package com.schmidt.benedikt.payroll_accounting.common.exception;

public class DuplicateEntryException extends RuntimeException {
    public DuplicateEntryException(String message, Exception ex) {
        super(message, ex);
    }
}
