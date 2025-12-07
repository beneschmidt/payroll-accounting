package com.schmidt.benedikt.payroll_accounting.fake_platform;

import com.schmidt.benedikt.payroll_accounting.fake_platform.application.googletimerecording.FakeGoogleTimeRecordingEntryDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * <p>For ease of use and to have the full process up and running in one startup, the fake external timerecording system
 * will be hosted as an endpoint inside the payroll system. In a normal world, this would be an outside system
 * that will only be accessed but not hosted here.
 * </p>
 * <p>
 * The structures used application wide like Filters and
 * {@link com.schmidt.benedikt.payroll_accounting.common.exception.GlobalExceptionHandler} still apply here, but
 * should of course also not be coming from the application package of the internal application, the platform should have
 * their own classes respectively. In a real life example this would not be an option anyway.
 * I just didn't want to copy them and have two identical classes lying around.
 * </p>
 * <p>
 * The Fake Platform does purposely not have bean validation. This way false data can be thrown in that does not
 * apply to the rules of the real payroll application, which can be to test the import of invalid data.
 * </p>
 */
@RestController
@RequestMapping("externalapi/google/timerecordings")
public class FakeGoogleTimeRecordingPlatform {

    private final Logger LOGGER = LoggerFactory.getLogger(FakeGoogleTimeRecordingPlatform.class);

    // temporarily holds timeEntries that can be pushed form the outside to simulate a timerecording system
    // with new entries of different creation times
    private final Set<FakeGoogleTimeRecordingEntryDto> timeEntries = new TreeSet<>(Comparator
            .comparing(FakeGoogleTimeRecordingEntryDto::getCreationTime)
            .thenComparing(FakeGoogleTimeRecordingEntryDto::getEmployee)
            .thenComparing(FakeGoogleTimeRecordingEntryDto::getDay));

    /**
     * @param since starting time to get all newer timeentries
     * @return time entries created since the given starting time
     */
    @GetMapping
    public List<FakeGoogleTimeRecordingEntryDto> getTimeEntryCreatedAfter(@RequestParam LocalDateTime since) {
        LOGGER.info("FAKE GOOGLE TIME RECORDINGS - getting all time recording entries created after {}", since);
        return timeEntries.stream().filter(e -> since.isBefore(e.getCreationTime())).toList();
    }

    /**
     * this is just to fiddle with the platform to throw in fake new entries with a new creation time
     * In a real life scenario these entries would come from the platform itself through user interaction and probably
     * a different API, but it makes life easier for this fake platform
     *
     * @param newTimeEntries
     * @return the newly created time entries
     */
    @PostMapping
    public List<FakeGoogleTimeRecordingEntryDto> addTempTimeEntries(@RequestBody List<FakeGoogleTimeRecordingEntryDto> newTimeEntries) {
        LocalDateTime creationTime = LocalDateTime.now();
        LOGGER.info("FAKE GOOGLE TIME RECORDINGS - adding {} new time recording entries with creation time {} ", newTimeEntries.size(), creationTime);
        newTimeEntries.forEach(e -> {
            e.setCreationTime(creationTime);
            timeEntries.add(e);
        });
        LOGGER.info("FAKE GOOGLE TIME RECORDINGS - {} new time recording entries with creation time {} added", newTimeEntries.size(), creationTime);
        return newTimeEntries;
    }

    /**
     * clears the temporary map to be able to throw in new fresh data if something broken was thrown in
     */
    @DeleteMapping()
    public void clear() {
        LOGGER.info("FAKE GOOGLE TIME RECORDINGS - clearing the current list");
        int size = timeEntries.size();
        timeEntries.clear();
        LOGGER.info("FAKE GOOGLE TIME RECORDINGS - cleared {} entries", size);
    }

}
