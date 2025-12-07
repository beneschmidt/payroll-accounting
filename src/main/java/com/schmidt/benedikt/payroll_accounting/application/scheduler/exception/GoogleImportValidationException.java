package com.schmidt.benedikt.payroll_accounting.application.scheduler.exception;

import java.util.List;

public class GoogleImportValidationException extends GoogleImportApiException {
    private final List<String> violations;

    public GoogleImportValidationException(String message, List<String> violations) {
        super(message, null);
        this.violations = violations;
    }

    public List<String> getViolations() {
        return violations;
    }
}
