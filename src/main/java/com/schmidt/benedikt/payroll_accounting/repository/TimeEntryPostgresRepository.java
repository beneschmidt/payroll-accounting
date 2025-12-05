package com.schmidt.benedikt.payroll_accounting.repository;

import com.schmidt.benedikt.payroll_accounting.domain.TimeEntryPostgres;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TimeEntryPostgresRepository extends JpaRepository<TimeEntryPostgres, Long> {
}
