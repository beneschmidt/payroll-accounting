package com.schmidt.benedikt.payroll_accounting.repository;

import com.schmidt.benedikt.payroll_accounting.domain.WorkingHours;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WorkingHoursRepository extends MongoRepository<WorkingHours, String>, WorkingHoursSearchRepository {

    List<WorkingHours> findByClientAndEmployeeAndDay(String client, Integer employee, LocalDate day);

    List<WorkingHours> findByClient(String client);

    List<WorkingHours> findByClientAndEmployee(String client, Integer employee);

    List<WorkingHours> search(String client, Integer employee, LocalDate day, LocalDate endDay);
}
