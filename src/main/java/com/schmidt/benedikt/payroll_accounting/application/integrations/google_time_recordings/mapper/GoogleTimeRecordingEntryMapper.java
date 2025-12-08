package com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.mapper;

import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.dto.GoogleTimeRecordingEntryDto;
import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.common.utils.HoursCalculationUtils;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntrySource;
import org.springframework.stereotype.Service;

/**
 * mapper for imported google recording entries
 * this is currently a one way communication, entries will be parsed to be internally saved
 * but they will not be returned to the external system, therefore no mapper to the DTO is currently needed
 */
@Service
public class GoogleTimeRecordingEntryMapper {

    public TimeEntry fromDto(GoogleTimeRecordingEntryDto dto, Client client, TimeEntrySource source) {
        if (dto == null) return null;

        TimeEntry model = new TimeEntry();
        model.setClient(client);
        model.setSource(source);
        model.setDay(dto.getDay());
        model.setEmployee(dto.getEmployee());
        // depending on the external systems structure, it might be necessary to map the external user to an internal user
        // or if no usr can or should be mapped, a named system user could be used
        // -> model.setUsr(dto.usr);
        model.setStartTime(dto.getStart());
        model.setEndTime(dto.getEnd());
        model.setPause(dto.getPause());
        model.setHours(HoursCalculationUtils.calculateHours(dto.getStart(), dto.getEnd(), dto.getPause()));

        return model;
    }
}
