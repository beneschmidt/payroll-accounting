package com.schmidt.benedikt.payroll_accounting.repository;

import com.schmidt.benedikt.payroll_accounting.domain.ExternalSyncTime;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExternalSyncRepository extends JpaRepository<ExternalSyncTime, String> {
    ExternalSyncTime findBySystem(String system);
}
