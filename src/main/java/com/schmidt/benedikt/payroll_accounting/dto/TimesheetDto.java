package com.schmidt.benedikt.payroll_accounting.dto;

import java.time.YearMonth;
import java.util.List;

public record TimesheetDto(
        String client,
        Integer employee,
        Integer user,
        YearMonth month,
        List<TimesheetEntryDto> entries
) {
}
