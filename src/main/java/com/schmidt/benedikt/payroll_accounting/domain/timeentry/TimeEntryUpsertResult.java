package com.schmidt.benedikt.payroll_accounting.domain.timeentry;

import com.schmidt.benedikt.payroll_accounting.common.operations.UpsertResultType;

public record TimeEntryUpsertResult(
        TimeEntry entry,
        UpsertResultType resultType
) {}
