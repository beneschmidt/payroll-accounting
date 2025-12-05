package com.schmidt.benedikt.payroll_accounting.service;

import java.time.YearMonth;

public record MonthlyEntriesKey(
        String client,
        Integer employee,
        YearMonth month
) {
}
