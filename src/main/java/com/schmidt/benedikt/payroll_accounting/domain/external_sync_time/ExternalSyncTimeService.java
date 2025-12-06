package com.schmidt.benedikt.payroll_accounting.domain.external_sync_time;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service to save and read the last succcessfull sync times of external sync jobs
 */
@Service
public class ExternalSyncTimeService {

    private final ExternalSyncRepository repository;

    public ExternalSyncTimeService(ExternalSyncRepository repository) {
        this.repository = repository;
    }

    /**
     * @param system
     * @return last sync time; current LocalDateTime if it hasn't been synced yet
     */
    public LocalDateTime getLastSyncTime(String system) {
        ExternalSyncTime byClient = repository.findBySystem(system);

        return byClient == null ? LocalDateTime.now() : byClient.getSyncTime();
    }

    /**
     * update the last sync time for the system; an entry is created if no sync time has been saved yet
     *
     * @param system
     * @param lastSuccessfullSyncTime
     */
    public void updateLastSyncTime(String system, LocalDateTime lastSuccessfullSyncTime) {
        ExternalSyncTime existing = repository.findById(system).orElse(null);

        if (existing == null) {
            ExternalSyncTime created = new ExternalSyncTime();
            created.setSystem(system);
            created.setSyncTime(lastSuccessfullSyncTime);
            repository.save(created);  // inserts new
        } else {
            existing.setSyncTime(lastSuccessfullSyncTime);
            repository.save(existing); // updates existing
        }
    }
}
