package com.schmidt.benedikt.payroll_accounting.service;

import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;

import java.time.YearMonth;

public record MonthlyEntriesKey(
        String client,
        Integer employee,
        YearMonth month
) {
    public static MonthlyEntriesKey fromTimeEntry(TimeEntry timeEntry){
        return new MonthlyEntriesKey(timeEntry.getClient().getName(), timeEntry.getEmployee(), YearMonth.from(timeEntry.getDay()));
    }
}
