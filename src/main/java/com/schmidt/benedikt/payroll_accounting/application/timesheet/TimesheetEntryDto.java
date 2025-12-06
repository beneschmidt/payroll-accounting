package com.schmidt.benedikt.payroll_accounting.application.timesheet;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.schmidt.benedikt.payroll_accounting.application.timesheet.annotation.ValidTimesheetEntryDto;
import jakarta.validation.constraints.NotNull;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * a single time entry that is packed inside a {@link TimesheetDto}
 *
 * @param day
 * @param start
 * @param end
 * @param pause
 * @param hours
 */
@ValidTimesheetEntryDto
public record TimesheetEntryDto(
        @NotNull
        LocalDate day,
        @NotNull
        LocalTime start,
        @NotNull
        LocalTime end,
        @NotNull
        Duration pause,

        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
        Double hours) {
}
