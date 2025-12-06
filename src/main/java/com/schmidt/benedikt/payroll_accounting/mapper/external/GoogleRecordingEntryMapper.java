package com.schmidt.benedikt.payroll_accounting.mapper.external;

import com.schmidt.benedikt.payroll_accounting.domain.Client;
import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.dto.external.GoogleRecordingEntryDto;
import com.schmidt.benedikt.payroll_accounting.utils.HoursCalculationUtils;
import org.springframework.stereotype.Service;

/**
 * mapper for imported google recording entries
 * this is currently a one way communication, entries will be parsed to be internally saved
 * but they will not be returned to the external system, therefore no mapper to the DTO is currently needed
 */
@Service
public class GoogleRecordingEntryMapper {

    public TimeEntry fromDto(GoogleRecordingEntryDto dto, Client client) {
        if (dto == null) return null;

        TimeEntry model = new TimeEntry();
        model.setClient(client);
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
