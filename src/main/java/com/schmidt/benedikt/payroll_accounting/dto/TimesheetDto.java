package com.schmidt.benedikt.payroll_accounting.dto;

import java.time.YearMonth;
import java.util.List;

/**
 * Full timesheet for requests that send information packed in monthly sheets
 * @param client
 * @param employee
 * @param user
 * @param month
 * @param entries
 */
public record TimesheetDto(
        String client,
        Integer employee,
        Integer user,
        YearMonth month,
        List<TimesheetEntryDto> entries
) {
}
