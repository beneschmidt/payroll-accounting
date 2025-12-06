package com.schmidt.benedikt.payroll_accounting.domain.external_sync_time;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ExternalSyncRepository extends JpaRepository<ExternalSyncTime, String> {
    ExternalSyncTime findBySystem(String system);
}
