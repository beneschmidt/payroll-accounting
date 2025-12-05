package com.schmidt.benedikt.payroll_accounting.service;

import com.schmidt.benedikt.payroll_accounting.domain.ExternalSyncTime;
import com.schmidt.benedikt.payroll_accounting.repository.ExternalSyncRepository;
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

    public LocalDateTime getLastSyncTime(String client) {
        ExternalSyncTime byClient = repository.findBySystem(client);

        return byClient == null ? LocalDateTime.now() : byClient.getSyncTime();
    }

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
