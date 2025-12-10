package com.schmidt.benedikt.payroll_accounting.domain.timeentry.lock;

import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntry;

import java.time.YearMonth;
import java.util.Comparator;

/**
 * A common processing nominator for {@link TimeEntry} operations.
 * It can be used to group multiple {@link TimeEntry} to an operational group that can be processed together
 * while also making it possible to ensure one-at-a-time execution for that specific block.
 * <p>
 * In terms of time entries, it is very likely that these entries will be created and saved in a monthly manner
 * for a client and employee
 *
 * @param client
 * @param employee
 * @param month
 */
public record MonthlyTimeEntriesKey(
        String client,
        Integer employee,
        YearMonth month
) {
    public static MonthlyTimeEntriesKey fromTimeEntry(TimeEntry timeEntry) {
        return new MonthlyTimeEntriesKey(timeEntry.getClient().getName(), timeEntry.getEmployee(), YearMonth.from(timeEntry.getDay()));
    }

    public static Comparator<MonthlyTimeEntriesKey> comparator() {
        return Comparator
                .comparing(MonthlyTimeEntriesKey::client)
                .thenComparing(MonthlyTimeEntriesKey::employee)
                .thenComparing(MonthlyTimeEntriesKey::month);
    }
}
