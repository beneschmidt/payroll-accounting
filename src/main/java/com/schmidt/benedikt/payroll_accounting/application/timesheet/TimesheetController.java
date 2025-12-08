package com.schmidt.benedikt.payroll_accounting.application.timesheet;

import com.schmidt.benedikt.payroll_accounting.application.ApiErrorDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

@Tag(
        name = "Timesheet API",
        description = """
                Provides operations to manage employee timesheets, including retrieving monthly records
                and submitting new time entries. A timesheet represents a collection of daily time entries
                for a given employee, client, and month, and is transformed into internal time entry
                structures for processing within the payroll system.
                """
)
@RestController
@RequestMapping("/api/timesheets")
public class TimesheetController {

    private final TimesheetService timesheetService;

    public TimesheetController(TimesheetService timesheetService) {
        this.timesheetService = timesheetService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a monthly timesheet",
            description = """
                    Creates a monthly timesheet for a specific employee, and month.
                    Client and creation user will be automatically filled through the authenticated user and system.
                    A timesheet contains one entry per working day.
                    The server automatically calculates the `hours` field for each entry.
                    
                    Additionally a list of upsert operations will be provided, so that the UI can show entry specific
                    information if necessary
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Timesheet successfully created",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TimesheetDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation failed, e.g. missing fields, invalid types/date formatting",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorDto.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "data cannot be saved because of constraints, e.g. duplicated entries",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorDto.class))
            )
    })
    public TimesheetCreationResultDto create(@Valid @RequestBody TimesheetDto timesheetDto) {
        return timesheetService.createTimesheet(timesheetDto);
    }

    @Operation(
            summary = "Get timesheet for an employee and month",
            description = "Returns the monthly timesheet for the specified employee and month.",
            parameters = {
                    @Parameter(
                            name = "employee",
                            description = "Employee identifier",
                            example = "77",
                            required = true
                    ),
                    @Parameter(
                            name = "month",
                            description = "Target month in ISO format (YYYY-MM)",
                            example = "2025-04",
                            required = true
                    )
            }
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Timesheet retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TimesheetDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation failed, e.g. missing fields, invalid types/date formatting",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Timesheet not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorDto.class))
            )
    })
    @GetMapping
    public TimesheetDto getTimesheetForEmployeeAndMonth(@RequestParam Integer employee,
                                                        @RequestParam YearMonth month) {
        return timesheetService.searchMonthlyTimesheetForEmployee(employee, month);
    }

}
