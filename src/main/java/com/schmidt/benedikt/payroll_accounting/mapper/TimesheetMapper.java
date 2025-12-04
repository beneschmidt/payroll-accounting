package com.schmidt.benedikt.payroll_accounting.mapper;

import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.dto.TimesheetDto;
import com.schmidt.benedikt.payroll_accounting.dto.TimesheetEntryDto;
import org.springframework.stereotype.Service;

import java.time.Duration;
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

            model.setHours(calculateHours(entry));

            return model;
        }).toList();
    }

    private Double calculateHours(TimesheetEntryDto dto) {
        Duration work = Duration.between(dto.start(), dto.end()).minus(dto.pause());
        return work.toMinutes() / 60.0;
    }
}
