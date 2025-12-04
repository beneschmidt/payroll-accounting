package com.schmidt.benedikt.payroll_accounting.service;

import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.dto.WorkingHoursDto;
import com.schmidt.benedikt.payroll_accounting.mapper.WorkingHoursMapper;
import com.schmidt.benedikt.payroll_accounting.repository.TimeEntryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Deprecated
@Service
public class WorkingHoursService {

    private final TimeEntryRepository repo;
    private final WorkingHoursMapper mapper;

    public WorkingHoursService(TimeEntryRepository repo, WorkingHoursMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    public WorkingHoursDto create(WorkingHoursDto dto) {
        TimeEntry entity = mapper.fromDto(dto);
        TimeEntry saved = repo.save(entity);
        return mapper.toDto(saved);
    }

    public List<WorkingHoursDto> createBulk(List<WorkingHoursDto> dto) {
        if (dto == null || dto.isEmpty()) {
            return List.of();
        }

        List<TimeEntry> workingHours = mapper.fromDtos(dto);

        List<TimeEntry> saved = repo.saveAll(workingHours);

        return mapper.toDtos(saved);
    }

    public List<WorkingHoursDto> search(String client, Integer employee, LocalDate startDay, LocalDate endDay) {
        return mapper.toDtos(repo.search(client, employee, startDay, endDay));
    }

}
