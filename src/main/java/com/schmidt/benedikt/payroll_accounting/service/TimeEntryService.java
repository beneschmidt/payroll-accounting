package com.schmidt.benedikt.payroll_accounting.service;

import com.schmidt.benedikt.payroll_accounting.config.logging.Plogger;
import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.dto.TimesheetDto;
import com.schmidt.benedikt.payroll_accounting.dto.external.GoogleRecordingEntryDto;
import com.schmidt.benedikt.payroll_accounting.mapper.TimesheetMapper;
import com.schmidt.benedikt.payroll_accounting.mapper.external.GoogleRecordingEntryMapper;
import com.schmidt.benedikt.payroll_accounting.repository.TimeEntryRepository;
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

    public TimeEntryService(TimeEntryRepository repository, TimesheetMapper timesheetMapper, GoogleRecordingEntryMapper googleRecordingEntryMapper, MonthlyEntriesLockManager monthlyEntriesLockManager) {
        this.repository = repository;
        this.timesheetMapper = timesheetMapper;
        this.googleRecordingEntryMapper = googleRecordingEntryMapper;
        this.monthlyEntriesLockManager = monthlyEntriesLockManager;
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

        List<TimeEntry> timeEntries = timesheetMapper.fromDto(dto);

        MonthlyEntriesKey key = new MonthlyEntriesKey(dto.client(), dto.employee(), dto.month());
        List<TimeEntry> saved = this.saveMonthlyTimeEntriesLocked(key, timeEntries);

        return timesheetMapper.toDto(saved);
    }

    private List<TimeEntry> saveMonthlyTimeEntriesLocked(MonthlyEntriesKey key, List<TimeEntry> timeEntries) {
        ReentrantLock lock = monthlyEntriesLockManager.acquire(key);

        lock.lock();
        try {
            return repository.saveAll(timeEntries);
        } finally {
            lock.unlock();
        }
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


    // EXTERNAL

    public void processImportedGoogleEntries(List<GoogleRecordingEntryDto> timeRecordingEntries) {
        List<TimeEntry> timeEntries = timeRecordingEntries.stream().map(googleRecordingEntryMapper::postgresFromDto).toList();

        // these timeentries can be wildly mixed for employee and day
        // in order to safely store them in the DB, they need to be grouped for the respective key to save them in chunks

        Map<MonthlyEntriesKey, List<TimeEntry>> groupedTimeEntries = timeEntries.stream()
                .collect(Collectors.groupingBy(timeEntry -> {
                    return new MonthlyEntriesKey(timeEntry.getClient(), timeEntry.getEmployee(), YearMonth.from(timeEntry.getDay()));
                }));

        for (Map.Entry<MonthlyEntriesKey, List<TimeEntry>> entry : groupedTimeEntries.entrySet()) {
            List<TimeEntry> saved = this.saveMonthlyTimeEntriesLocked(entry.getKey(), entry.getValue());
        }
    }


}
