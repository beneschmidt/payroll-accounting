package com.schmidt.benedikt.payroll_accounting.common.operations;

/**
 * Helper enum to tell how an upsert action was performed
 */
public enum UpsertResultType {
    INSERTED, UPDATED, SKIPPED
}
