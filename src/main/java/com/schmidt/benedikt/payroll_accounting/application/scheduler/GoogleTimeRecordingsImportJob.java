package com.schmidt.benedikt.payroll_accounting.application.scheduler;

import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.GoogleTimeRecordingEntryDto;
import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.GoogleTimeRecordingsClient;
import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.GoogleTimeRecordingsImportService;
import com.schmidt.benedikt.payroll_accounting.application.scheduler.exception.GoogleImportApiClientException;
import com.schmidt.benedikt.payroll_accounting.application.scheduler.exception.GoogleImportApiServerException;
import com.schmidt.benedikt.payroll_accounting.application.scheduler.exception.GoogleImportValidationException;
import com.schmidt.benedikt.payroll_accounting.common.operations.UpsertResultType;
import com.schmidt.benedikt.payroll_accounting.domain.external_sync_time.ExternalSyncTimeService;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntrySource;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntryUpsertResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class GoogleTimeRecordingsImportJob {

    private static final Logger LOGGER = LoggerFactory.getLogger(GoogleTimeRecordingsImportJob.class);
    private static final String GOOGLE_TIME_RECORDING_SYSTEM = "google-time-recording";
    // the entry source is very important to tell the saving service what priority the operation has on existing data
    private static final TimeEntrySource TIME_ENTRY_SOURCE = TimeEntrySource.GOOGLE_IMPORT_JOB;

    private final GoogleTimeRecordingsClient googleTimeRecordingsClient;
    private final ExternalSyncTimeService externalSyncTimeService;
    private final GoogleTimeRecordingsImportService googleTimeRecordingsImportService;

    public GoogleTimeRecordingsImportJob(GoogleTimeRecordingsClient googleTimeRecordingsClient, ExternalSyncTimeService externalSyncTimeService, GoogleTimeRecordingsImportService googleTimeRecordingsImportService) {
        this.googleTimeRecordingsImportService = googleTimeRecordingsImportService;
        this.googleTimeRecordingsClient = googleTimeRecordingsClient;
        this.externalSyncTimeService = externalSyncTimeService;
    }

    /**
     * automatically imports time recordings from an external source and tries to save them in a database.
     * The import (currently) works or fails completely. Underlying services try their best to handle conflicts
     * gracefully by applying priority orders on the imported data. As an import from a system that is closer to
     * the real truth than e.g. monthly UI inserts, the operation is given a high priority which may result in updates
     * of existing data.
     * <p>
     * INFO: the import job should definitely save import statistics like runtime, success
     * and inserts/updates/skips in the database. This is currently not implemented.
     * </p>
     * <p>
     * INFO: on import failure because of bad data, retrying everything with the same sync time will likely
     * result in recurring failures. It would be extremely helpful to import data at all cost and store it
     * in a separate failures table if they cannot be saved in the actual table. This way faulty data would
     * not block any further import forever or until data on the server side is fixed.
     * This is currently not implemented.
     * </p>
     */
    @Scheduled(cron = "${google.timrecordings.cronschedule}")
    public void importGoogleTimeEntries() {
        LOGGER.info("starting google time recordings sync");
        LocalDateTime lastSyncTime = null;

        try {
            lastSyncTime = externalSyncTimeService.getLastSyncTime(GOOGLE_TIME_RECORDING_SYSTEM);
            LocalDateTime nextSyncTime = LocalDateTime.now();

            List<GoogleTimeRecordingEntryDto> dtos = googleTimeRecordingsClient.fetchTimeEntriesSince(lastSyncTime);

            if (dtos == null || dtos.isEmpty()) {
                LOGGER.info("No time recording entries found since {}", lastSyncTime);
            } else {
                List<TimeEntryUpsertResult> timeEntryUpsertResults = googleTimeRecordingsImportService.processGoogleEntries(dtos, TIME_ENTRY_SOURCE);

                long inserted = timeEntryUpsertResults.stream().filter(r -> r.resultType() == UpsertResultType.INSERTED).count();
                long updated = timeEntryUpsertResults.stream().filter(r -> r.resultType() == UpsertResultType.UPDATED).count();
                long skipped = timeEntryUpsertResults.stream().filter(r -> r.resultType() == UpsertResultType.SKIPPED).count();

                LOGGER.info("Synced {} time recording entries since {}: {} inserted, {} updated, {} skipped", dtos.size(), lastSyncTime, inserted, updated, skipped);


                // INFO it would be extremely helpful to save the syncs statistics in the database
            }

            // it's important to only update the time if the sync was successful
            // then it can pick up again at the same time it tried on the last run with no data loss
            externalSyncTimeService.updateLastSyncTime(GOOGLE_TIME_RECORDING_SYSTEM, nextSyncTime);
        } catch (GoogleImportValidationException e) {
            // this might be a permanent failure on data side, retry is unlikely to fix it
            LOGGER.error("Google sync failed due to invalid data: {}", e.getViolations());
        } catch (GoogleImportApiClientException e) {
            // this might be a permanent failure in the request, retry is unlikely to fix it
            LOGGER.error("Bad request to Google API", e);
        } catch (GoogleImportApiServerException e) {
            // INFO a retry might be possible here, not implemented though
            LOGGER.warn("Google API server exception", e);
        } catch (Exception e) {
            LOGGER.error("Failed to sync time recording entries since {}", lastSyncTime, e);
        } finally {
            LOGGER.info("google time recordings sync finished");
        }
    }


}
