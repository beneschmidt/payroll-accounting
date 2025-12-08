package com.schmidt.benedikt.payroll_accounting.domain.timeentry;

/**
 * Time entry sources with priorities. Saving entries can use these
 * priorities to decide what to do on conflicting entries.
 */
public enum TimeEntrySource {
    USER(0), GOOGLE_IMPORT_JOB(100);

    private final int priority;

    TimeEntrySource(int p) {
        this.priority = p;
    }

    public int priority() {
        return priority;
    }
}
