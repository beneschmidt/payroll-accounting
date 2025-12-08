package com.schmidt.benedikt.payroll_accounting.application.timesheet.dto;

import com.schmidt.benedikt.payroll_accounting.common.operations.UpsertResultType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Schema(description = "Represents the result of a single time entry upsert operation and how it possibly handled a conflict")
public record TimesheetCreationResultEntryDto(

        @Schema(description = "Work day", example = "2025-04-03", format = "date")
        @NotNull
        LocalDate day,

        @Schema(description = "the result of the upsert operation", example = "INSERTED")
        @NotNull
        UpsertResultType result) {
}
