package com.schmidt.benedikt.payroll_accounting.repository;

import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;

import java.time.LocalDate;
import java.util.List;

public interface TimeEntrySearchRepository {
    List<TimeEntry> search(String client, Integer employee, LocalDate day, LocalDate endDay);
}
