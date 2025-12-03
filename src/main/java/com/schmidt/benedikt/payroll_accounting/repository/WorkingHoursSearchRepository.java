package com.schmidt.benedikt.payroll_accounting.repository;

import com.schmidt.benedikt.payroll_accounting.domain.WorkingHours;

import java.time.LocalDate;
import java.util.List;

public interface WorkingHoursSearchRepository {
    List<WorkingHours> search(String client, Integer employee, LocalDate day, LocalDate endDay);
}
