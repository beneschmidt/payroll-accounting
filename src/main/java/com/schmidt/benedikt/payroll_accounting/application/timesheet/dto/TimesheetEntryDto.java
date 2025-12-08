package com.schmidt.benedikt.payroll_accounting.application.timesheet.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.schmidt.benedikt.payroll_accounting.application.timesheet.annotation.ValidTimesheetEntryDto;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "A single daily working-time entry")
@ValidTimesheetEntryDto
public record TimesheetEntryDto(
        @Schema(description = "Work day", example = "2025-04-03", format = "date")
        @NotNull
        LocalDate day,

        @Schema(description = "Start time of work", example = "08:00", format = "time")
        @NotNull
        LocalTime start,

        @Schema(description = "End time of work", example = "17:00", format = "time")
        @NotNull
        LocalTime end,

        @Schema(description = "Break duration in ISO-8601 format", example = "PT30M")
        @NotNull
        Duration pause,

        @Schema(description = "calculated hours of work time", example = "8.0")
        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
        Double hours) {
}
