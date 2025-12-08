package com.schmidt.benedikt.payroll_accounting.domain.timeentry;

import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TimeEntryRepository extends JpaRepository<TimeEntry, Long> {

    @Query("""
            SELECT t FROM TimeEntry t
            WHERE (:clientName IS NULL OR t.client.name = :clientName)
              AND (:employee IS NULL OR t.employee = :employee)
              AND (t.day >= COALESCE(:startDay, t.day))
              AND (t.day <= COALESCE(:endDay, t.day))
            """)
    List<TimeEntry> search(
            @Param("clientName") String clientName,
            @Param("employee") Integer employee,
            @Param("startDay") LocalDate startDay,
            @Param("endDay") LocalDate endDay
    );

    Optional<TimeEntry> findByClientAndEmployeeAndDay(Client client, Integer employee, LocalDate day);

}
