package com.schmidt.benedikt.payroll_accounting.application.timesheet.mapper;

import com.schmidt.benedikt.payroll_accounting.application.timesheet.dto.TimesheetCreationResultDto;
import com.schmidt.benedikt.payroll_accounting.application.timesheet.dto.TimesheetDto;
import com.schmidt.benedikt.payroll_accounting.application.timesheet.dto.TimesheetCreationResultEntryDto;
import com.schmidt.benedikt.payroll_accounting.application.timesheet.dto.TimesheetEntryDto;
import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntrySource;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntryUpsertResult;
import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;
import com.schmidt.benedikt.payroll_accounting.common.utils.HoursCalculationUtils;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.List;

@Service
public class TimesheetMapper {

    /**
     * mapping from an upsert operation to the database; holds separate additional information on the upsert operation
     *
     * @param entity
     * @return a monthly timesheet
     */
    public TimesheetCreationResultDto upsertToDto(List<TimeEntryUpsertResult> entity) {
        if (entity == null || entity.isEmpty()) return null;

        TimeEntry first = entity.getFirst().entry();

        List<TimesheetEntryDto> timesheetEntries = entity.stream()
                .map(timeEntryResult -> new TimesheetEntryDto(
                        timeEntryResult.entry().getDay(),
                        timeEntryResult.entry().getStartTime(),
                        timeEntryResult.entry().getEndTime(),
                        timeEntryResult.entry().getPause(),
                        timeEntryResult.entry().getHours())).toList();
        List<TimesheetCreationResultEntryDto> upsertResults = entity.stream()
                .map(timeEntryResult -> new TimesheetCreationResultEntryDto(
                        timeEntryResult.entry().getDay(),
                        timeEntryResult.resultType())).toList();
        TimesheetDto timesheetDto = new TimesheetDto(first.getEmployee(), YearMonth.from(first.getDay()),
                timesheetEntries);
        return new TimesheetCreationResultDto(timesheetDto, upsertResults);
    }

    /**
     * straight mapping from the database
     *
     * @param entries
     * @return a monthly timesheet
     */
    public TimesheetDto toDto(List<TimeEntry> entries) {
        if (entries == null || entries.isEmpty()) return null;

        TimeEntry first = entries.getFirst();

        List<TimesheetEntryDto> timesheetEntries = entries.stream()
                .map(timeEntryResult -> new TimesheetEntryDto(
                        timeEntryResult.getDay(),
                        timeEntryResult.getStartTime(),
                        timeEntryResult.getEndTime(),
                        timeEntryResult.getPause(),
                        timeEntryResult.getHours())).toList();
        return new TimesheetDto(first.getEmployee(), YearMonth.from(first.getDay()),
                timesheetEntries);
    }

    public List<TimeEntry> fromDto(TimesheetDto dto, Client clientRef, Usr usrRef, TimeEntrySource source) {
        return dto.entries().stream().map(entry -> {
            TimeEntry model = new TimeEntry();
            model.setClient(clientRef);
            model.setUsr(usrRef);
            model.setEmployee(dto.employee());
            model.setSource(source);
            model.setDay(entry.day());
            model.setStartTime(entry.start());
            model.setEndTime(entry.end());
            model.setPause(entry.pause());

            model.setHours(HoursCalculationUtils.calculateHours(entry.start(), entry.end(), entry.pause()));

            return model;
        }).toList();
    }
}
