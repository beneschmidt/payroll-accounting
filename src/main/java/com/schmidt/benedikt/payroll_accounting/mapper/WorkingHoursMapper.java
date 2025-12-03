package com.schmidt.benedikt.payroll_accounting.mapper;

import com.schmidt.benedikt.payroll_accounting.domain.WorkingHours;
import com.schmidt.benedikt.payroll_accounting.dto.WorkingHoursDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkingHoursMapper {

    public WorkingHoursDto toDto(WorkingHours entity) {
        if (entity == null) return null;
        return new WorkingHoursDto(
                entity.getId(),
                entity.getClient(),
                entity.getUser(),
                entity.getEmployee(),
                entity.getDay(),
                entity.getHours()
        );
    }

    public WorkingHours fromDto(WorkingHoursDto dto) {
        WorkingHours wh = new WorkingHours();
        wh.setId(dto.id());
        wh.setClient(dto.client());
        wh.setUser(dto.user());
        wh.setEmployee(dto.employee());
        wh.setDay(dto.day());
        wh.setHours(dto.hours());
        return wh;
    }

    public List<WorkingHours> fromDtos(List<WorkingHoursDto> workingHoursDtos) {
        return workingHoursDtos.stream().map(this::fromDto).toList();
    }

    public List<WorkingHoursDto> toDtos(List<WorkingHours> workingHours) {
        return workingHours.stream().map(this::toDto).toList();
    }
}
