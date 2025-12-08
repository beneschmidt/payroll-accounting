package com.schmidt.benedikt.payroll_accounting.common.exception;

public class EntityNotFoundException extends RuntimeException {
    public EntityNotFoundException(String entityName, Object value) {
        super(entityName + " '"+value+"' not found");
    }
}
