package com.schmidt.benedikt.payroll_accounting.mapper;

import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.dto.WorkingHoursDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Deprecated
@Service
public class WorkingHoursMapper {

    public WorkingHoursDto toDto(TimeEntry entity) {
        if (entity == null) return null;
        return new WorkingHoursDto(entity.getId(), entity.getClient(), entity.getUser(), entity.getEmployee(), entity.getDay(), entity.getStart(), entity.getEnd(), entity.getPause(), entity.getHours());
    }

    public TimeEntry fromDto(WorkingHoursDto dto) {
        TimeEntry wh = new TimeEntry();
        wh.setId(dto.id());
        wh.setClient(dto.client());
        wh.setUser(dto.user());
        wh.setEmployee(dto.employee());
        wh.setDay(dto.day());
        wh.setStart(dto.start());
        wh.setEnd(dto.end());
        wh.setPause(dto.pause());

        // TODO hours calculation

        return wh;
    }

    public List<TimeEntry> fromDtos(List<WorkingHoursDto> workingHoursDtos) {
        return workingHoursDtos.stream().map(this::fromDto).toList();
    }

    public List<WorkingHoursDto> toDtos(List<TimeEntry> workingHours) {
        return workingHours.stream().map(this::toDto).toList();
    }
}
