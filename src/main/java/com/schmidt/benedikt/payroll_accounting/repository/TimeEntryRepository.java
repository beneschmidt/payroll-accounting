package com.schmidt.benedikt.payroll_accounting.repository;

import com.schmidt.benedikt.payroll_accounting.domain.TimeEntry;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TimeEntryRepository extends MongoRepository<TimeEntry, String>, TimeEntrySearchRepository {

    List<TimeEntry> findByClientAndEmployeeAndDay(String client, Integer employee, LocalDate day);

    List<TimeEntry> findByClient(String client);

    List<TimeEntry> findByClientAndEmployee(String client, Integer employee);

    List<TimeEntry> search(String client, Integer employee, LocalDate day, LocalDate endDay);
}
