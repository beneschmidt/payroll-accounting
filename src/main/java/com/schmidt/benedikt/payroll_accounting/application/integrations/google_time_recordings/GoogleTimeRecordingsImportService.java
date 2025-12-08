package com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings;

import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntryService;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntrySource;
import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * service for storing google time recordings
 */
@Service
@Validated
public class GoogleTimeRecordingsImportService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GoogleTimeRecordingsImportService.class);
    private static final String CLIENT = "google";
    // the entry source will always be
    private static final TimeEntrySource TIME_ENTRY_SOURCE = TimeEntrySource.GOOGLE_IMPORT_JOB;

    private final TimeEntryService timeEntryService;
    private final GoogleTimeRecordingEntryMapper googleTimeRecordingEntryMapper;
    private final EntityManager entityManager;

    public GoogleTimeRecordingsImportService(TimeEntryService timeEntryService, GoogleTimeRecordingEntryMapper googleTimeRecordingEntryMapper, EntityManager entityManager) {
        this.timeEntryService = timeEntryService;
        this.googleTimeRecordingEntryMapper = googleTimeRecordingEntryMapper;
        this.entityManager = entityManager;
    }

    /**
     * mapping and saving external google time record entries into the respective database structure
     *
     * @param timeRecordingEntries
     */
    public void processImportedGoogleEntries(@Valid List<GoogleTimeRecordingEntryDto> timeRecordingEntries) {
        LOGGER.info("processing {} imported time recording entries", timeRecordingEntries.size());
        Client clientRef = entityManager.getReference(Client.class, CLIENT);
        List<TimeEntry> timeEntries = timeRecordingEntries
                .stream()
                .map(dto
                        -> googleTimeRecordingEntryMapper.fromDto(dto, clientRef, TIME_ENTRY_SOURCE))
                .toList();

        timeEntryService.saveTimeEntries(timeEntries);
        LOGGER.info("{} imported time recording entries saved", timeRecordingEntries.size());
    }
}
