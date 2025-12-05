package com.schmidt.benedikt.payroll_accounting.mapper;

import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.domain.TimeEntryPostgres;
import com.schmidt.benedikt.payroll_accounting.dto.TimesheetDto;
import com.schmidt.benedikt.payroll_accounting.dto.TimesheetEntryDto;
import com.schmidt.benedikt.payroll_accounting.utils.HoursCalculationUtils;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.List;

@Service
public class TimesheetMapper {


    public TimesheetDto toDto(List<TimeEntry> entity) {
        if (entity == null || entity.isEmpty()) return null;

        TimeEntry first = entity.get(0);

        List<TimesheetEntryDto> timesheetEntries = entity.stream().map(timeEntry -> {
            return new TimesheetEntryDto(timeEntry.getDay(), timeEntry.getStart(), timeEntry.getEnd(), timeEntry.getPause(), timeEntry.getHours());
        }).toList();
        return new TimesheetDto(first.getClient(), first.getEmployee(), first.getUser(), YearMonth.from(first.getDay()),
                timesheetEntries);
    }

    public TimesheetDto postgresToDto(List<TimeEntryPostgres> entity) {
        if (entity == null || entity.isEmpty()) return null;

        TimeEntryPostgres first = entity.get(0);

        List<TimesheetEntryDto> timesheetEntries = entity.stream().map(timeEntry -> {
            return new TimesheetEntryDto(timeEntry.getDay(), timeEntry.getStartTime(), timeEntry.getEndTime(), timeEntry.getPause(), timeEntry.getHours());
        }).toList();
        return new TimesheetDto(first.getClient(), first.getEmployee(), first.getUsr(), YearMonth.from(first.getDay()),
                timesheetEntries);
    }

    public List<TimeEntry> fromDto(TimesheetDto dto) {
        return dto.entries().stream().map(entry -> {
            TimeEntry model = new TimeEntry();
            model.setClient(dto.client());
            model.setUser(dto.user());
            model.setEmployee(dto.employee());
            model.setDay(entry.day());
            model.setStart(entry.start());
            model.setEnd(entry.end());
            model.setPause(entry.pause());

            model.setHours(HoursCalculationUtils.calculateHours(entry.start(), entry.end(), entry.pause()));

            return model;
        }).toList();
    }

    public List<TimeEntryPostgres> postgresFromDto(TimesheetDto dto) {
        return dto.entries().stream().map(entry -> {
            TimeEntryPostgres model = new TimeEntryPostgres();
            model.setClient(dto.client());
            model.setUsr(dto.user());
            model.setEmployee(dto.employee());
            model.setDay(entry.day());
            model.setStartTime(entry.start());
            model.setEndTime(entry.end());
            model.setPause(entry.pause());

            model.setHours(HoursCalculationUtils.calculateHours(entry.start(), entry.end(), entry.pause()));

            return model;
        }).toList();
    }
}
