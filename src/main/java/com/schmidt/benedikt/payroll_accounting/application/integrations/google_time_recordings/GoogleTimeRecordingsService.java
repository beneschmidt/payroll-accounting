package com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings;

import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntryService;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * service for storing google time recordings
 */
@Service
public class GoogleTimeRecordingsService {

    public static final String CLIENT = "google";
    private final TimeEntryService timeEntryService;
    private final GoogleTimeRecordingEntryMapper googleTimeRecordingEntryMapper;
    private final EntityManager entityManager;

    public GoogleTimeRecordingsService(TimeEntryService timeEntryService, GoogleTimeRecordingEntryMapper googleTimeRecordingEntryMapper, EntityManager entityManager) {
        this.timeEntryService = timeEntryService;
        this.googleTimeRecordingEntryMapper = googleTimeRecordingEntryMapper;
        this.entityManager = entityManager;
    }

    /**
     * mapping and saving external google time record entries into the respective database structure
     *
     * @param timeRecordingEntries
     */
    public void processImportedGoogleEntries(List<GoogleTimeRecordingEntryDto> timeRecordingEntries) {
        Client clientRef = entityManager.getReference(Client.class, CLIENT);
        List<TimeEntry> timeEntries = timeRecordingEntries
                .stream()
                .map(dto -> googleTimeRecordingEntryMapper.fromDto(dto, clientRef)).toList();

        timeEntryService.saveTimeEntries(timeEntries);
    }
}
