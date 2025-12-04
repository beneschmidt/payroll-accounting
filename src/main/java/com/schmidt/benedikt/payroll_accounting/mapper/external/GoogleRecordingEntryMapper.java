package com.schmidt.benedikt.payroll_accounting.mapper.external;

import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.dto.external.GoogleRecordingEntryDto;
import org.springframework.stereotype.Service;

@Service
public class GoogleRecordingEntryMapper {

    public TimeEntry fromDto(GoogleRecordingEntryDto entity) {
        if (entity == null) return null;

        TimeEntry model = new TimeEntry();
        model.setClient(entity.getClient());
        model.setDay(entity.getDay());
        model.setEmployee(entity.getEmployee());
        model.setUser(entity.getEmployee());
        model.setStart(entity.getStart());
        model.setEnd(entity.getEnd());
        model.setPause(entity.getPause());

        return model;
    }

    public GoogleRecordingEntryDto toDto(TimeEntry object) {
        GoogleRecordingEntryDto dto = new GoogleRecordingEntryDto();
        dto.setClient(object.getClient());
        dto.setDay(object.getDay());
        dto.setEmployee(object.getEmployee());
        dto.setStart(object.getStart());
        dto.setEnd(object.getEnd());
        dto.setPause(object.getPause());
        return dto;
    }
}
