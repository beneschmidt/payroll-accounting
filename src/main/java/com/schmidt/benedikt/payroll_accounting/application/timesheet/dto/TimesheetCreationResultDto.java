package com.schmidt.benedikt.payroll_accounting.application.timesheet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;

import java.util.List;

@Schema(description = "Result of a timesheet creation with additional information about the creation")
public record TimesheetCreationResultDto(
        @Schema(description = "Created timesheet")
        @Valid
        TimesheetDto timesheet,

        @Schema(description = "List of upsert information for each entry")
        @Nullable
        List<TimesheetCreationResultEntryDto> upsertDetails
) {
}
