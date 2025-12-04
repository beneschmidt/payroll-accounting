package com.schmidt.benedikt.payroll_accounting.service;

import com.schmidt.benedikt.payroll_accounting.config.logging.Plogger;
import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.dto.TimesheetDto;
import com.schmidt.benedikt.payroll_accounting.dto.external.GoogleRecordingEntryDto;
import com.schmidt.benedikt.payroll_accounting.mapper.external.GoogleRecordingEntryMapper;
import com.schmidt.benedikt.payroll_accounting.mapper.TimesheetMapper;
import com.schmidt.benedikt.payroll_accounting.repository.TimeEntryRepository;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
public class TimeEntryService {

    private static final Plogger log = Plogger.get();

    private final TimeEntryRepository repository;
    private final TimesheetMapper timesheetMapper;
    private final GoogleRecordingEntryMapper googleRecordingEntryMapper;

    public TimeEntryService(TimeEntryRepository repository, TimesheetMapper timesheetMapper, GoogleRecordingEntryMapper googleRecordingEntryMapper) {
        this.repository = repository;
        this.timesheetMapper = timesheetMapper;
        this.googleRecordingEntryMapper = googleRecordingEntryMapper;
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

    /**
     * TODO should be blocking for dtos with the same client/employee/month
     *
     * @param dto monthly timesheet with daily entries
     * @return saved timesheet
     */
    public TimesheetDto create(TimesheetDto dto) {
        log.info("saving {} timeentries", dto.entries().size());
        log.info(dto);
        List<TimeEntry> entities = timesheetMapper.fromDto(dto);
        List<TimeEntry> saved = repository.saveAll(entities);
        return timesheetMapper.toDto(saved);
    }

    /**
     * @param client
     * @param employee
     * @param month
     * @return a monthly timesheet from timeentries in the db based on client, emplyoee and month
     */
    public TimesheetDto searchMonthlyTimesheet(String client, Integer employee, YearMonth month) {
        log.debug("searching for client {}, employee {}, month {}", client, employee, month);
        List<TimeEntry> timeEntries = repository.search(client, employee, month.atDay(1), month.atEndOfMonth());
        return timesheetMapper.toDto(timeEntries);
    }

    // EXTERNAL

    public void processImportedEntries(List<GoogleRecordingEntryDto> timerecordingEntries) {
        List<TimeEntry> entities = timerecordingEntries.stream().map(googleRecordingEntryMapper::fromDto).toList();
        repository.saveAll(entities);
    }

}
