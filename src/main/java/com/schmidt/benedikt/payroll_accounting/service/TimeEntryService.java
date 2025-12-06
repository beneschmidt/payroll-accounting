package com.schmidt.benedikt.payroll_accounting.service;

import com.schmidt.benedikt.payroll_accounting.domain.Client;
import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.domain.Usr;
import com.schmidt.benedikt.payroll_accounting.dto.TimesheetDto;
import com.schmidt.benedikt.payroll_accounting.dto.external.GoogleRecordingEntryDto;
import com.schmidt.benedikt.payroll_accounting.mapper.TimesheetMapper;
import com.schmidt.benedikt.payroll_accounting.mapper.external.GoogleRecordingEntryMapper;
import com.schmidt.benedikt.payroll_accounting.repository.TimeEntryRepository;
import com.schmidt.benedikt.payroll_accounting.utils.Plogger;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

@Service
public class TimeEntryService {

    private static final Plogger log = Plogger.get();

    private final TimeEntryRepository repository;
    private final TimesheetMapper timesheetMapper;
    private final GoogleRecordingEntryMapper googleRecordingEntryMapper;
    private final MonthlyEntriesLockManager monthlyEntriesLockManager;
    private final EntityManager entityManager;

    public TimeEntryService(TimeEntryRepository repository, TimesheetMapper timesheetMapper, GoogleRecordingEntryMapper googleRecordingEntryMapper, MonthlyEntriesLockManager monthlyEntriesLockManager, EntityManager entityManager) {
        this.repository = repository;
        this.timesheetMapper = timesheetMapper;
        this.googleRecordingEntryMapper = googleRecordingEntryMapper;
        this.monthlyEntriesLockManager = monthlyEntriesLockManager;
        this.entityManager = entityManager;
    }

    /**
     *
     * @param timesheets List of timesheets for possibly different clients/employees/months
     * @return saved timesheets
     */
    public List<TimesheetDto> createBulk(List<TimesheetDto> timesheets) {
        if (timesheets == null || timesheets.isEmpty()) {
            return List.of();
        }

        List<TimesheetDto> savedTimesheets = new ArrayList<>();
        for (TimesheetDto sheet : timesheets) {
            TimesheetDto savedTimesheet = this.create(sheet);
            savedTimesheets.add(savedTimesheet);
        }

        return savedTimesheets;
    }


    @Transactional
    public TimesheetDto create(TimesheetDto dto) {
        log.info("saving {} timeentries of timesheet for month {}", dto.entries().size(), dto.month());

        Client clientRef = entityManager.getReference(Client.class, dto.client());
        Usr usrRef = entityManager.getReference(Usr.class, dto.user());
        List<TimeEntry> timeEntries = timesheetMapper.fromDto(dto, clientRef, usrRef);

        MonthlyEntriesKey key = new MonthlyEntriesKey(dto.client(), dto.employee(), dto.month());
        List<TimeEntry> saved = this.saveMonthlyTimeEntriesLocked(key, timeEntries);

        return timesheetMapper.toDto(saved);
    }

    /**
     * @param client
     * @param employee
     * @param month
     * @return a monthly timesheet from timeentries in the db based on client, emplyoee and month
     */
    public TimesheetDto searchMonthlyTimesheet(String client, Integer employee, YearMonth month) {
        log.info("searching for client {}, employee {}, month {}", client, employee, month);
        List<TimeEntry> timeEntries = repository.search(client, employee, month.atDay(1), month.atEndOfMonth());
        return timesheetMapper.toDto(timeEntries);
    }

    public void cleanTimeEntries() {
        log.info("cleaning all timeentries!!");
        repository.deleteAll();
    }


    /**
     * tries to save time recording entries from the external google system
     *
     * @param timeRecordingEntries
     */
    public void processImportedGoogleEntries(List<GoogleRecordingEntryDto> timeRecordingEntries) {
        Client clientRef = entityManager.getReference(Client.class, "google");
        List<TimeEntry> timeEntries = timeRecordingEntries.stream().map(dto -> {
            return googleRecordingEntryMapper.fromDto(dto, clientRef);
        }).toList();

        // these timeentries can be wildly mixed for employee and day
        // in order to safely store them in the DB, they need to be grouped for the respective key to save them in chunks

        Map<MonthlyEntriesKey, List<TimeEntry>> groupedTimeEntries = timeEntries
                .stream()
                .collect(Collectors.groupingBy(MonthlyEntriesKey::fromTimeEntry));

        for (Map.Entry<MonthlyEntriesKey, List<TimeEntry>> entry : groupedTimeEntries.entrySet()) {
            List<TimeEntry> saved = this.saveMonthlyTimeEntriesLocked(entry.getKey(), entry.getValue());
        }
    }

    /**
     * function uses a lock on a {@link MonthlyEntriesKey} to make sure multiple save calls of entries with the same
     * decisive characteristics don't interfere with each other. If the function is called multiple times for the same key,
     * the lock will block until previous calls are finished.
     *
     * @param key         the locking key
     * @param timeEntries
     * @return all saved entries
     */
    private List<TimeEntry> saveMonthlyTimeEntriesLocked(MonthlyEntriesKey key, List<TimeEntry> timeEntries) {

        // NOTE: this lock only works if the app only runs in one jvm, it's not scaling
        // for a horizontal scaling approach with multiple instances running, something like a redis lock would be necessary
        ReentrantLock lock = monthlyEntriesLockManager.acquire(key);

        lock.lock();
        try {
            return repository.saveAll(timeEntries);
        } finally {
            lock.unlock();
        }
    }
}
