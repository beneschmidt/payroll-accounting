package com.schmidt.benedikt.payroll_accounting.controller.googletimerecording;

import com.schmidt.benedikt.payroll_accounting.dto.external.GoogleRecordingEntryDto;
import com.schmidt.benedikt.payroll_accounting.utils.Plogger;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * For ease of use and to have the full process up and running in one startup, the fake external timerecording system
 * will be hosted as an endpoint inside the payroll system. In a normal world, this would be an outside system
 * that will only be accessed but not hosted here.
 */
@RestController
@RequestMapping("externalapi/google/timerecordings")
public class FakeGoogleTimeRecordingPlatform {

    public static final String GOOGLE_CLIENT = "google";
    private final Plogger log = Plogger.get();

    // temporarily holds timeEntries that can be pushed form the outside to simulate a timerecording system
    // with new entries of different creation times
    private final Set<GoogleRecordingEntryDto> timeEntries = new TreeSet<>(Comparator
            .comparing(GoogleRecordingEntryDto::getCreationTime)
            .thenComparing(GoogleRecordingEntryDto::getEmployee)
            .thenComparing(GoogleRecordingEntryDto::getDay));

    /**
     * @param since starting point to get all newer timeentries
     * @return new created time entries since starting point
     */
    @GetMapping
    public List<GoogleRecordingEntryDto> getTimeEntryCreatedAfter(@RequestParam LocalDateTime since) {
        log.info("FAKE GOOGLE TIME RECORDINGS - getting all time recording entries created after {}", since);
        return timeEntries.stream().filter(e -> since.isBefore(e.getCreationTime())).toList();
    }

    @PostMapping
    public List<GoogleRecordingEntryDto> addTempTimeEntries(@RequestBody List<GoogleRecordingEntryDto> newTimeEntries) {
        LocalDateTime creationTime = LocalDateTime.now();
        log.info("FAKE GOOGLE TIME RECORDINGS - adding {} new time recording entries with creation time {} ", newTimeEntries.size(), creationTime);
        newTimeEntries.forEach(e -> {
            e.setCreationTime(creationTime);
            e.setClient(GOOGLE_CLIENT);
            timeEntries.add(e);
        });
        return newTimeEntries;
    }
}
