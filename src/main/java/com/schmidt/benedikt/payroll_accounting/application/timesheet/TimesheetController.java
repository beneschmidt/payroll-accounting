package com.schmidt.benedikt.payroll_accounting.application.timesheet;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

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
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Timesheet successfully created",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TimesheetDto.class),
                            examples = @ExampleObject("""
                                    {
                                      "employee": 77,
                                      "month": "2025-04",
                                      "entries": [
                                        {
                                          "day": "2025-04-01",
                                          "start": "08:00",
                                          "end": "16:30",
                                          "pause": "PT30M",
                                          "hours": 8.0
                                        },
                                        {
                                          "day": "2025-04-02",
                                          "start": "08:00",
                                          "end": "16:30",
                                          "pause": "PT30M",
                                          "hours": 8.0
                                        }
                                      ]
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation failed, e.g. missing fields, invalid types/date formatting",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject("""
                                    {
                                        "status": 400,
                                        "message": "One or more fields in the request body are invalid",
                                        "errors": [
                                            {
                                                "field": "employee",
                                                "message": "must not be null"
                                            }
                                        ]
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "data cannot be saved because of constraints, e.g. duplicated entries",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject("""
                                    {
                                        "status": 409,
                                        "message": "time entries already existing"
                                    }
                                    """)
                    )
            )
    })
    public TimesheetDto create(@Valid @RequestBody TimesheetDto timesheetDto) {
        return timesheetService.createTimesheet(timesheetDto);
    }

    @GetMapping
    public TimesheetDto getTimesheetForEmployeeAndMonth(@RequestParam String client,
                                                        @RequestParam Integer employee,
                                                        @RequestParam YearMonth month) {
        return timesheetService.searchMonthlyTimesheetForEmployee(client, employee, month);
    }

}
