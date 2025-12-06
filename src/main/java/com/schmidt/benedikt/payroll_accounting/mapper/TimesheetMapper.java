package com.schmidt.benedikt.payroll_accounting.mapper;

import com.schmidt.benedikt.payroll_accounting.domain.Client;
import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.domain.Usr;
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

        TimeEntry first = entity.getFirst();

        List<TimesheetEntryDto> timesheetEntries = entity.stream().map(timeEntry -> new TimesheetEntryDto(timeEntry.getDay(), timeEntry.getStartTime(), timeEntry.getEndTime(), timeEntry.getPause(), timeEntry.getHours())).toList();
        return new TimesheetDto(first.getClient().getName(), first.getEmployee(), first.getUsr().getId(), YearMonth.from(first.getDay()),
                timesheetEntries);
    }

    public List<TimeEntry> fromDto(TimesheetDto dto, Client clientRef, Usr usrRef) {
        return dto.entries().stream().map(entry -> {
            TimeEntry model = new TimeEntry();
            model.setClient(clientRef); // this should be a reference
            model.setUsr(usrRef);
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
