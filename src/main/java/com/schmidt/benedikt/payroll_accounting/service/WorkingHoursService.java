package com.schmidt.benedikt.payroll_accounting.service;

import com.schmidt.benedikt.payroll_accounting.domain.WorkingHours;
import com.schmidt.benedikt.payroll_accounting.dto.WorkingHoursDto;
import com.schmidt.benedikt.payroll_accounting.mapper.WorkingHoursMapper;
import com.schmidt.benedikt.payroll_accounting.repository.WorkingHoursRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class WorkingHoursService {

    private final WorkingHoursRepository repo;
    private final WorkingHoursMapper mapper;

    public WorkingHoursService(WorkingHoursRepository repo, WorkingHoursMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    public WorkingHoursDto create(WorkingHoursDto dto) {
        WorkingHours entity = mapper.fromDto(dto);
        WorkingHours saved = repo.save(entity);
        return mapper.toDto(saved);
    }

    public List<WorkingHoursDto> createBulk(List<WorkingHoursDto> workingHoursDtos) {
        if (workingHoursDtos == null || workingHoursDtos.isEmpty()) {
            return List.of();
        }

        List<WorkingHours> workingHours = mapper.fromDtos(workingHoursDtos);

        List<WorkingHours> saved = repo.saveAll(workingHours);

        return mapper.toDtos(saved);
    }

    public List<WorkingHoursDto> search(String client, Integer employee, LocalDate startDay, LocalDate endDay) {
        return mapper.toDtos(repo.search(client, employee, startDay, endDay));
    }

    public List<WorkingHoursDto> getByClient(String client) {
        return repo.findByClient(client).stream()
                .map(mapper::toDto)
                .toList();
    }

}
