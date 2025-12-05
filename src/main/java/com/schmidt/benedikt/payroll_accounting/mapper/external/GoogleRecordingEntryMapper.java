package com.schmidt.benedikt.payroll_accounting.mapper.external;

import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.dto.external.GoogleRecordingEntryDto;
import com.schmidt.benedikt.payroll_accounting.utils.HoursCalculationUtils;
import org.springframework.stereotype.Service;

@Service
public class GoogleRecordingEntryMapper {

    public TimeEntry fromDto(GoogleRecordingEntryDto dto) {
        if (dto == null) return null;

        TimeEntry model = new TimeEntry();
        model.setClient(dto.getClient());
        model.setDay(dto.getDay());
        model.setEmployee(dto.getEmployee());
        model.setUsr(dto.getEmployee());
        model.setStartTime(dto.getStart());
        model.setEndTime(dto.getEnd());
        model.setPause(dto.getPause());
        model.setHours(HoursCalculationUtils.calculateHours(dto.getStart(), dto.getEnd(), dto.getPause()));

        return model;
    }

    public TimeEntry postgresFromDto(GoogleRecordingEntryDto dto) {
        if (dto == null) return null;

        TimeEntry model = new TimeEntry();
        model.setClient(dto.getClient());
        model.setDay(dto.getDay());
        model.setEmployee(dto.getEmployee());
        model.setUsr(dto.getEmployee());
        model.setStartTime(dto.getStart());
        model.setEndTime(dto.getEnd());
        model.setPause(dto.getPause());
        model.setHours(HoursCalculationUtils.calculateHours(dto.getStart(), dto.getEnd(), dto.getPause()));

        return model;
    }

    public GoogleRecordingEntryDto toDto(TimeEntry timeEntry) {
        GoogleRecordingEntryDto dto = new GoogleRecordingEntryDto();
        dto.setClient(timeEntry.getClient());
        dto.setDay(timeEntry.getDay());
        dto.setEmployee(timeEntry.getEmployee());
        dto.setStart(timeEntry.getStartTime());
        dto.setEnd(timeEntry.getEndTime());
        dto.setPause(timeEntry.getPause());
        return dto;
    }

    public GoogleRecordingEntryDto postgresToDto(TimeEntry timeEntry) {
        GoogleRecordingEntryDto dto = new GoogleRecordingEntryDto();
        dto.setClient(timeEntry.getClient());
        dto.setDay(timeEntry.getDay());
        dto.setEmployee(timeEntry.getEmployee());
        dto.setStart(timeEntry.getStartTime());
        dto.setEnd(timeEntry.getEndTime());
        dto.setPause(timeEntry.getPause());
        return dto;
    }
}
