package com.schmidt.benedikt.payroll_accounting.application.timesheet;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.YearMonth;
import java.util.List;

/**
 * Full timesheet for requests that send information packed in monthly sheets
 *
 * @param employee
 * @param month
 * @param entries
 */
public record TimesheetDto(

        @NotNull
        @Positive
        Integer employee,

        @NotNull
        YearMonth month,

        @Valid
        List<TimesheetEntryDto> entries
) {
}
