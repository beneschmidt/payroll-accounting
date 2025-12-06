package com.schmidt.benedikt.payroll_accounting.application.timesheet;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/timesheets")
public class TimesheetController {

    private final TimesheetService timesheetService;

    public TimesheetController(TimesheetService timesheetService) {
        this.timesheetService = timesheetService;
    }

    @PostMapping
    public TimesheetDto create(@Valid @RequestBody TimesheetDto timesheetDto) {
        return timesheetService.createTimesheet(timesheetDto);
    }


    // info: different endpoint name to make usage in frontend easier, so no need to switch http content type to json-list for example
    @PostMapping("/bulk")
    public List<TimesheetDto> create(@RequestBody List<TimesheetDto> timesheets) {
        return timesheetService.createTimesheets(timesheets);
    }

    @GetMapping
    public TimesheetDto getTimesheetForEmployeeAndMonth(@RequestParam String client,
                                                        @RequestParam Integer employee,
                                                        @RequestParam YearMonth month) {
        //return timeEntryService.search(client, employee, startDay, endDay);
        return timesheetService.searchMonthlyTimesheetForEmployee(client, employee, month);
    }


//    // only while implementing
//    @PostMapping("/clean")
//    public void cleanTimeEntries() {
//        timesheetService.cleanTimeEntries();
//    }

}
