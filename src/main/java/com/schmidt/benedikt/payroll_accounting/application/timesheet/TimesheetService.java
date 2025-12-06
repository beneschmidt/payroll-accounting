package com.schmidt.benedikt.payroll_accounting.application.timesheet;

import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntryService;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
public class TimesheetService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TimesheetService.class);
    private final TimeEntryService timeEntryService;
    private final TimesheetMapper timesheetMapper;
    private final EntityManager entityManager;

    public TimesheetService(TimeEntryService timeEntryService, TimesheetMapper timesheetMapper, EntityManager entityManager) {
        this.timeEntryService = timeEntryService;
        this.timesheetMapper = timesheetMapper;
        this.entityManager = entityManager;
    }

    /**
     *
     * @param timesheets List of timesheets for possibly different clients/employees/months
     * @return saved timesheets
     */
    public List<TimesheetDto> createTimesheets(List<TimesheetDto> timesheets) {
        if (timesheets == null || timesheets.isEmpty()) {
            return List.of();
        }

        List<TimesheetDto> savedTimesheets = new ArrayList<>();
        for (TimesheetDto sheet : timesheets) {
            TimesheetDto savedTimesheet = this.createTimesheet(sheet);
            savedTimesheets.add(savedTimesheet);
        }

        return savedTimesheets;
    }


    @Transactional
    public TimesheetDto createTimesheet(TimesheetDto dto) {
        LOGGER.info("saving {} timeentries of timesheet for month {}, user {}", dto.entries().size(), dto.month(), dto.user());

        Client clientRef = entityManager.getReference(Client.class, dto.client());
        Usr usrRef = entityManager.getReference(Usr.class, dto.user());
        List<TimeEntry> timeEntries = timesheetMapper.fromDto(dto, clientRef, usrRef);

        List<TimeEntry> saved = timeEntryService.saveTimeEntries(timeEntries);

        return timesheetMapper.toDto(saved);
    }

    /**
     * @param client
     * @param employee
     * @param month
     * @return a monthly timesheet from timeentries in the db based on client, emplyoee and month
     */
    public TimesheetDto searchMonthlyTimesheetForEmployee(String client, Integer employee, YearMonth month) {
        LOGGER.info("searching for client {}, employee {}, month {}", client, employee, month);
        List<TimeEntry> timeEntries = timeEntryService.searchEntriesForClientEmployeeAndDayRange(client, employee, month.atDay(1), month.atEndOfMonth());
        return timesheetMapper.toDto(timeEntries);
    }
}
