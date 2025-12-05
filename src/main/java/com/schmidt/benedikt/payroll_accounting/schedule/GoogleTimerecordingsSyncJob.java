package com.schmidt.benedikt.payroll_accounting.schedule;

import com.schmidt.benedikt.payroll_accounting.config.external.GoogleTimeRecordingsProperties;
import com.schmidt.benedikt.payroll_accounting.dto.external.GoogleRecordingEntryDto;
import com.schmidt.benedikt.payroll_accounting.service.ExternalSyncTimeService;
import com.schmidt.benedikt.payroll_accounting.service.TimeEntryService;
import com.schmidt.benedikt.payroll_accounting.service.external.GoogleTimeRecordingsService;
import com.schmidt.benedikt.payroll_accounting.utils.Plogger;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class GoogleTimerecordingsSyncJob {

    private static final Plogger log = Plogger.get();
    public static final String GOOGLE_TIME_RECORDING_SYSTEM = "google";
    private final TimeEntryService timeEntryService;
    private final GoogleTimeRecordingsService googleTimerecordingsService;
    private final GoogleTimeRecordingsProperties properties;
    private final ExternalSyncTimeService externalSyncTimeService;

    public GoogleTimerecordingsSyncJob(TimeEntryService timeEntryService, GoogleTimeRecordingsService googleTimerecordingsService, GoogleTimeRecordingsProperties properties, ExternalSyncTimeService externalSyncTimeService) {
        this.timeEntryService = timeEntryService;
        this.googleTimerecordingsService = googleTimerecordingsService;
        this.properties = properties;
        this.externalSyncTimeService = externalSyncTimeService;
    }

    @Scheduled(cron = "${google.timrecordings.cronschedule}")
    public void syncTimeEntries() {
        try {
            LocalDateTime lastSyncTime = externalSyncTimeService.getLastSyncTime(GOOGLE_TIME_RECORDING_SYSTEM);
            LocalDateTime nextSyncTime = LocalDateTime.now();

            List<GoogleRecordingEntryDto> dtos = googleTimerecordingsService.fetchTimeEntriesSince(lastSyncTime);

            if (dtos == null || dtos.isEmpty()) {
                log.info("No time recording entries found since " + lastSyncTime);
            } else {
                timeEntryService.processImportedGoogleEntries(dtos);
                log.info("Synced {} time recording entries since {}", dtos.size(), lastSyncTime);
            }

            // it's important to only update the time if the sync was successfull
            externalSyncTimeService.updateLastSyncTime(GOOGLE_TIME_RECORDING_SYSTEM, nextSyncTime);
        } catch (Exception e) {
            log.error("Failed to sync time recording entries since ", e);
            // TODO exception handling
        }
    }


}
