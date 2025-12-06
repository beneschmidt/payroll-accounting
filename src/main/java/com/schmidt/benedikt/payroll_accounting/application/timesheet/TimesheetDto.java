package com.schmidt.benedikt.payroll_accounting.application.timesheet;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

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

        @NotNull
        @NotBlank
        String client,

        @NotNull
        @Positive
        Integer employee,

        @NotNull
        @Positive
        Long user,

        @NotNull
        YearMonth month,

        @Valid
        List<TimesheetEntryDto> entries
) {
}
