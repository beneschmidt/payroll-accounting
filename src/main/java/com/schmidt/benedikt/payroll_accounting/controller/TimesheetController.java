package com.schmidt.benedikt.payroll_accounting.controller;

import com.schmidt.benedikt.payroll_accounting.dto.TimesheetDto;
import com.schmidt.benedikt.payroll_accounting.service.TimeEntryService;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/timesheets")
public class TimesheetController {

    private final TimeEntryService timeEntryService;

    public TimesheetController(TimeEntryService timeEntryService) {
        this.timeEntryService = timeEntryService;
    }

    @PostMapping
    public TimesheetDto create(@RequestBody TimesheetDto timesheetDto) {
        return timeEntryService.create(timesheetDto);
    }


    @PostMapping("/postgres")
    public TimesheetDto createPostgres(@RequestBody TimesheetDto timesheetDto) {
        return timeEntryService.createPostgres(timesheetDto);
    }

    // info: different endpoint name to make usage in frontend easier, so no need to switch http content type to json-list for example
    @PostMapping("/bulk")
    public List<TimesheetDto> create(@RequestBody List<TimesheetDto> timesheets) {
        return timeEntryService.createBulk(timesheets);
    }

    @GetMapping
    public TimesheetDto getTimesheetForEmployeeAndMonth(@RequestParam String client,
                                                        @RequestParam Integer employee,
                                                        @RequestParam YearMonth month) {
        //return timeEntryService.search(client, employee, startDay, endDay);
        return timeEntryService.searchMonthlyTimesheet(client, employee, month);
    }

}
