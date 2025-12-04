package com.schmidt.benedikt.payroll_accounting.controller;

import com.schmidt.benedikt.payroll_accounting.config.logging.Plogger;
import com.schmidt.benedikt.payroll_accounting.dto.TimeEntryDto;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * For ease of use and to have the full process up and running in one startup, the fake external timerecording system
 * will be hosted as an endpoint inside the payroll system. In a normal world, this would be an outside system
 * that will only be accessed but not hosted here.
 */
@RestController
@RequestMapping("fakeapi/timerecordings")
public class FakeExternalTimeRecordingPlatform {

    private final Plogger log = Plogger.get();

    // temporarily holds timeEntries that can be pushed form the outside to simulate a timerecording system
    private final Set<TimeEntryDto> timeEntries = new TreeSet<>(Comparator.comparing(TimeEntryDto::getCreationTime));

    /**
     * @param since starting point to get all newer timeentries
     * @return new created time entries since starting point
     */
    @GetMapping
    public List<TimeEntryDto> getTimeEntryCreatedAfter(@RequestParam LocalDateTime since) {
        log.info("getting all time recordings created after {}", since);
        return timeEntries.stream().filter(e -> since.isBefore(e.getCreationTime())).toList();
    }

    @PostMapping
    public List<TimeEntryDto> addTempTimeEntries(@RequestBody List<TimeEntryDto> newTimeEntries) {
        LocalDateTime creationTime = LocalDateTime.now();
        log.info("adding {} new timeentries with creation time {} ", newTimeEntries.size(), creationTime);
        newTimeEntries.forEach(e -> {
            e.setCreationTime(creationTime);
            timeEntries.add(e);
        });
        return newTimeEntries;
    }
}
