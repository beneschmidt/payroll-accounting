package com.schmidt.benedikt.payroll_accounting.service;

import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.dto.TimesheetDto;
import com.schmidt.benedikt.payroll_accounting.mapper.TimesheetMapper;
import com.schmidt.benedikt.payroll_accounting.repository.TimeEntryRepository;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
public class TimeEntryService {

    private final TimeEntryRepository repo;
    private final TimesheetMapper mapper;

    public TimeEntryService(TimeEntryRepository repo, TimesheetMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    public List<TimesheetDto> createBulk(List<TimesheetDto> dto) {
        if (dto == null || dto.isEmpty()) {
            return List.of();
        }

        List<TimesheetDto> savedTimesheets = new ArrayList<>();
        for(TimesheetDto sheet: dto){
            TimesheetDto savedTimesheet = this.create(sheet);
            savedTimesheets.add(savedTimesheet);
        }

        return savedTimesheets;
    }

    public TimesheetDto create(TimesheetDto dto) {
        List<TimeEntry> entities = mapper.fromDto(dto);
        List<TimeEntry> saved = repo.saveAll(entities);
        return mapper.toDto(saved);
    }

    public TimesheetDto search(String client, Integer employee, YearMonth month) {
        List<TimeEntry> timeEntries = repo.search(client, employee, month.atDay(1), month.atEndOfMonth());
        return mapper.toDto(timeEntries);
    }

}
