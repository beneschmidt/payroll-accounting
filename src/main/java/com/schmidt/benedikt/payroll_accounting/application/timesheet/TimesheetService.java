package com.schmidt.benedikt.payroll_accounting.application.timesheet;

import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import com.schmidt.benedikt.payroll_accounting.domain.client.ClientService;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntryService;
import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;
import com.schmidt.benedikt.payroll_accounting.domain.usr.UsrService;
import com.schmidt.benedikt.payroll_accounting.security.AuthenticatedUserService;
import jakarta.persistence.EntityManager;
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
    private final EntityManager entityManager;
    private final ClientService clientService;
    private final UsrService usrService;
    private final AuthenticatedUserService authUser;

    public TimesheetService(TimeEntryService timeEntryService, TimesheetMapper timesheetMapper, EntityManager entityManager, ClientService clientService, UsrService usrService, AuthenticatedUserService authUser) {
        this.timeEntryService = timeEntryService;
        this.timesheetMapper = timesheetMapper;
        this.entityManager = entityManager;
        this.clientService = clientService;
        this.usrService = usrService;
        this.authUser = authUser;
    }

    @Transactional
    public TimesheetDto createTimesheet(TimesheetDto dto) {
        LOGGER.info("saving {} time entries of timesheet for month {}", dto.entries().size(), dto.month());

        Usr usr = authUser.getAuthenticatedUsr();
        Client client = usr.getClient();

        List<TimeEntry> timeEntries = timesheetMapper.fromDto(dto, client, usr);

        List<TimeEntry> saved = timeEntryService.saveTimeEntries(timeEntries);

        return timesheetMapper.toDto(saved);
    }

    /**
     * @param client
     * @param employee
     * @param month
     * @return a monthly timesheet from time entries in the db based on client, employee and month
     */
    public TimesheetDto searchMonthlyTimesheetForEmployee(String client, Integer employee, YearMonth month) {
        LOGGER.info("searching for client {}, employee {}, month {}", client, employee, month);
        List<TimeEntry> timeEntries = timeEntryService.searchEntriesForClientEmployeeAndDayRange(client, employee, month.atDay(1), month.atEndOfMonth());
        return timesheetMapper.toDto(timeEntries);
    }
}
