package com.schmidt.benedikt.payroll_accounting.controller;

import com.schmidt.benedikt.payroll_accounting.dto.WorkingHoursDto;
import com.schmidt.benedikt.payroll_accounting.service.WorkingHoursService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/working-hours")
public class WorkingHoursController {

    private final WorkingHoursService workingHoursService;

    public WorkingHoursController(WorkingHoursService workingHoursService) {
        this.workingHoursService = workingHoursService;
    }

    @PostMapping
    public WorkingHoursDto create(@RequestBody WorkingHoursDto workingHours) {
        return workingHoursService.create(workingHours);
    }

    // info: different endpoint name to make usage in frontend easier, so no need to switch http content type to json-list for example
    @PostMapping("/bulk")
    public List<WorkingHoursDto> create(@RequestBody List<WorkingHoursDto> workingHours) {
        return workingHoursService.createBulk(workingHours);
    }

    @GetMapping(path = "client/{client}")
    public List<WorkingHoursDto> getAll(@PathVariable String client) {
        return workingHoursService.getByClient(client);
    }

    @GetMapping
    public List<WorkingHoursDto> search(@RequestParam String client,
                                        @RequestParam(required = false) Integer employee,
                                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDay,
                                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDay) {
        return workingHoursService.search(client, employee, startDay, endDay);
    }

}
