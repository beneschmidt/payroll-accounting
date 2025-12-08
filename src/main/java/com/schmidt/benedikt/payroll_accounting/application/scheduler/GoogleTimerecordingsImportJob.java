package com.schmidt.benedikt.payroll_accounting.application.scheduler;

import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.GoogleTimeRecordingEntryDto;
import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.GoogleTimeRecordingsClient;
import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.GoogleTimeRecordingsImportService;
import com.schmidt.benedikt.payroll_accounting.application.scheduler.exception.GoogleImportApiClientException;
import com.schmidt.benedikt.payroll_accounting.application.scheduler.exception.GoogleImportApiServerException;
import com.schmidt.benedikt.payroll_accounting.application.scheduler.exception.GoogleImportValidationException;
import com.schmidt.benedikt.payroll_accounting.domain.external_sync_time.ExternalSyncTimeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class GoogleTimerecordingsImportJob {

    private static final Logger LOGGER = LoggerFactory.getLogger(GoogleTimerecordingsImportJob.class);
    private static final String GOOGLE_TIME_RECORDING_SYSTEM = "google-time-recording";

    private final GoogleTimeRecordingsClient googleTimerecordingsClient;
    private final ExternalSyncTimeService externalSyncTimeService;
    private final GoogleTimeRecordingsImportService googleTimeRecordingsImportService;

    public GoogleTimerecordingsImportJob(GoogleTimeRecordingsClient googleTimerecordingsClient, ExternalSyncTimeService externalSyncTimeService, GoogleTimeRecordingsImportService googleTimeRecordingsImportService) {
        this.googleTimeRecordingsImportService = googleTimeRecordingsImportService;
        this.googleTimerecordingsClient = googleTimerecordingsClient;
        this.externalSyncTimeService = externalSyncTimeService;
    }

    @Scheduled(cron = "${google.timrecordings.cronschedule}")
    public void syncTimeEntries() {
        LocalDateTime lastSyncTime = null;
        try {
            lastSyncTime = externalSyncTimeService.getLastSyncTime(GOOGLE_TIME_RECORDING_SYSTEM);
            LocalDateTime nextSyncTime = LocalDateTime.now();

            List<GoogleTimeRecordingEntryDto> dtos = googleTimerecordingsClient.fetchTimeEntriesSince(lastSyncTime);

            if (dtos == null || dtos.isEmpty()) {
                LOGGER.info("No time recording entries found since {}", lastSyncTime);
            } else {
                googleTimeRecordingsImportService.processImportedGoogleEntries(dtos);
                LOGGER.info("Synced {} time recording entries since {}", dtos.size(), lastSyncTime);
            }

            // it's important to only update the time if the sync was successfull
            externalSyncTimeService.updateLastSyncTime(GOOGLE_TIME_RECORDING_SYSTEM, nextSyncTime);
        } catch (GoogleImportValidationException e) {
            LOGGER.error("Google sync failed due to invalid data: {}", e.getViolations());
        } catch (GoogleImportApiClientException e) {
            // this might be a permanent failure, retry is unlikely to fix it
            LOGGER.error("Bad request to Google API", e);
        } catch (GoogleImportApiServerException e) {
            // INFO a retry might be possible here, not implemented though
            LOGGER.warn("Google API server exception", e);
        } catch (Exception e) {
            LOGGER.error("Failed to sync time recording entries since {}", lastSyncTime, e);
        }
    }


}
