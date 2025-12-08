package com.schmidt.benedikt.payroll_accounting.application.timesheet;

import com.schmidt.benedikt.payroll_accounting.application.timesheet.dto.TimesheetCreationResultDto;
import com.schmidt.benedikt.payroll_accounting.application.timesheet.dto.TimesheetDto;
import com.schmidt.benedikt.payroll_accounting.application.timesheet.mapper.TimesheetMapper;
import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntryService;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntrySource;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntryUpsertResult;
import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;
import com.schmidt.benedikt.payroll_accounting.security.AuthenticatedUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;

@Service
public class TimesheetService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TimesheetService.class);
    private final TimeEntryService timeEntryService;
    private final TimesheetMapper timesheetMapper;
    private final AuthenticatedUserService authUser;

    public TimesheetService(TimeEntryService timeEntryService, TimesheetMapper timesheetMapper, AuthenticatedUserService authUser) {
        this.timeEntryService = timeEntryService;
        this.timesheetMapper = timesheetMapper;
        this.authUser = authUser;
    }

    @Transactional
    public TimesheetCreationResultDto createTimesheet(TimesheetDto dto) {
        LOGGER.info("saving {} time entries of timesheet for month {}", dto.entries().size(), dto.month());

        Usr usr = authUser.getAuthenticatedUsr();
        Client client = usr.getClient();

        List<TimeEntry> timeEntries = timesheetMapper.fromDto(dto, client, usr, TimeEntrySource.USER);

        List<TimeEntryUpsertResult> saved = timeEntryService.saveTimeEntries(timeEntries);
        return timesheetMapper.upsertToDto(saved);
    }

    /**
     * @param employee
     * @param month
     * @return a monthly timesheet from time entries in the db based on client, employee and month
     */
    public TimesheetDto searchMonthlyTimesheetForEmployee(Integer employee, YearMonth month) {
        LOGGER.info("searching for employee {}, month {}", employee, month);
        List<TimeEntry> timeEntries = timeEntryService.searchEntriesForEmployeeAndDayRange(employee, month.atDay(1), month.atEndOfMonth());
        return timesheetMapper.toDto(timeEntries);
    }
}
