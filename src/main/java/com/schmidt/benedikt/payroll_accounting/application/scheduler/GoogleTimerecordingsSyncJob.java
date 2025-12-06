package com.schmidt.benedikt.payroll_accounting.application.scheduler;

import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.GoogleTimeRecordingEntryDto;
import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.GoogleTimeRecordingsFetchService;
import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.GoogleTimeRecordingsService;
import com.schmidt.benedikt.payroll_accounting.domain.external_sync_time.ExternalSyncTimeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class GoogleTimerecordingsSyncJob {

    private static final Logger LOGGER = LoggerFactory.getLogger(GoogleTimerecordingsSyncJob.class);
    public static final String GOOGLE_TIME_RECORDING_SYSTEM = "google-time-recording";
    private final GoogleTimeRecordingsFetchService googleTimerecordingsFetchService;
    private final ExternalSyncTimeService externalSyncTimeService;
    private final GoogleTimeRecordingsService googleTimeRecordingsService;

    public GoogleTimerecordingsSyncJob(GoogleTimeRecordingsFetchService googleTimerecordingsFetchService, ExternalSyncTimeService externalSyncTimeService, GoogleTimeRecordingsService googleTimeRecordingsService) {
        this.googleTimeRecordingsService = googleTimeRecordingsService;
        this.googleTimerecordingsFetchService = googleTimerecordingsFetchService;
        this.externalSyncTimeService = externalSyncTimeService;
    }

    @Scheduled(cron = "${google.timrecordings.cronschedule}")
    public void syncTimeEntries() {
        try {
            LocalDateTime lastSyncTime = externalSyncTimeService.getLastSyncTime(GOOGLE_TIME_RECORDING_SYSTEM);
            LocalDateTime nextSyncTime = LocalDateTime.now();

            List<GoogleTimeRecordingEntryDto> dtos = googleTimerecordingsFetchService.fetchTimeEntriesSince(lastSyncTime);

            if (dtos == null || dtos.isEmpty()) {
                LOGGER.info("No time recording entries found since {}", lastSyncTime);
            } else {
                googleTimeRecordingsService.processImportedGoogleEntries(dtos);
                LOGGER.info("Synced {} time recording entries since {}", dtos.size(), lastSyncTime);
            }

            // it's important to only update the time if the sync was successfull
            externalSyncTimeService.updateLastSyncTime(GOOGLE_TIME_RECORDING_SYSTEM, nextSyncTime);
        } catch (Exception e) {
            LOGGER.error("Failed to sync time recording entries since ", e);
            // TODO exception handling
        }
    }


}
