package com.schmidt.benedikt.payroll_accounting.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * a single time entry that is packed inside a {@link TimesheetDto}
 * @param day
 * @param start
 * @param end
 * @param pause
 * @param hours
 */
public record TimesheetEntryDto(LocalDate day,
                                LocalTime start,
                                LocalTime end,
                                Duration pause,
                                @JsonProperty(access = JsonProperty.Access.READ_ONLY)
                                Double hours) {
}
