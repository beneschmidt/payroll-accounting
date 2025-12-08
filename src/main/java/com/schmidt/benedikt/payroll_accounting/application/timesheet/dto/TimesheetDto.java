package com.schmidt.benedikt.payroll_accounting.application.timesheet.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Represents a monthly timesheet for an employee")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record TimesheetDto(

        @Schema(description = "Employee ID", example = "77")
        @NotNull
        @Positive
        Integer employee,

        @Schema(description = "Month of the timesheet in YYYY-MM format", example = "2025-04")
        @NotNull
        YearMonth month,

        @Schema(description = "List of daily entries within the timesheet")
        @Valid
        List<TimesheetEntryDto> entries
) {
}
