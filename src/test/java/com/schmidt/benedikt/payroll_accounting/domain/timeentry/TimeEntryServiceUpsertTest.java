package com.schmidt.benedikt.payroll_accounting.domain.timeentry;

import com.schmidt.benedikt.payroll_accounting.common.operations.UpsertResultType;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.lock.MonthlyEntriesLockManager;
import com.schmidt.benedikt.payroll_accounting.security.AuthenticatedUserService;
import com.schmidt.benedikt.payroll_accounting.testdata.TimeEntryTestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimeEntryServiceUpsertTest {

    @Mock
    private AuthenticatedUserService authenticatedUserService;

    @Mock
    private TimeEntryRepository repository;

    @Mock
    private MonthlyEntriesLockManager monthlyEntriesLockManager;


    @Mock
    private PlatformTransactionManager txManager;

    private TimeEntryService service;

    @BeforeEach
    void setup() {
        service = new TimeEntryService(repository, monthlyEntriesLockManager, authenticatedUserService, txManager);
    }

    @Test
    void upsert_inserts_whenNoExistingEntry() {
        TimeEntry newEntry = TimeEntryTestData.defaultEntry();

        when(monthlyEntriesLockManager.acquire(any())).thenReturn(new ReentrantLock());
        when(repository.findByClientAndEmployeeAndDay(newEntry.getClient(), newEntry.getEmployee(), newEntry.getDay())).thenReturn(Optional.empty());
        when(repository.save(newEntry)).thenReturn(newEntry);

        List<TimeEntryUpsertResult> results = service.saveTimeEntries(List.of(newEntry));

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().resultType()).isEqualTo(UpsertResultType.INSERTED);
    }

    @Test
    void upsert_skips_whenExistingEntryWithHigherPriority() {
        TimeEntry newEntry = TimeEntryTestData.defaultEntry();
        newEntry.setSource(TimeEntrySource.USER);
        TimeEntry savedEntry = TimeEntryTestData.defaultEntry();
        savedEntry.setSource(TimeEntrySource.GOOGLE_IMPORT_JOB);

        when(monthlyEntriesLockManager.acquire(any())).thenReturn(new ReentrantLock());
        when(repository.findByClientAndEmployeeAndDay(newEntry.getClient(), newEntry.getEmployee(), newEntry.getDay())).thenReturn(Optional.of(savedEntry));

        List<TimeEntryUpsertResult> results = service.saveTimeEntries(List.of(newEntry));

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().resultType()).isEqualTo(UpsertResultType.SKIPPED);
    }

    @Test
    void upsert_updates_whenExistingEntryWithLowerPriority() {
        TimeEntry newEntry = TimeEntryTestData.googleSystemEntry();

        TimeEntry existing = TimeEntryTestData.usrEntry();
        existing.setStartTime(LocalTime.of(6, 0, 0));
        existing.setEndTime(LocalTime.of(14, 0, 0));
        existing.setPause(Duration.ofHours(1));
        existing.setHours(7d);


        when(monthlyEntriesLockManager.acquire(any())).thenReturn(new ReentrantLock());
        when(repository.findByClientAndEmployeeAndDay(newEntry.getClient(), newEntry.getEmployee(), newEntry.getDay())).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        List<TimeEntryUpsertResult> results = service.saveTimeEntries(List.of(newEntry));

        assertThat(results).hasSize(1);
        assertThat(existing.getStartTime()).isEqualTo(newEntry.getStartTime());
        assertThat(existing.getEndTime()).isEqualTo(newEntry.getEndTime());
        assertThat(existing.getPause()).isEqualTo(newEntry.getPause());
        assertThat(existing.getHours()).isEqualTo(newEntry.getHours());
        assertThat(existing.getSource()).isEqualTo(newEntry.getSource());
        assertThat(existing.getUsr()).isNull();
        assertThat(results.getFirst().resultType()).isEqualTo(UpsertResultType.UPDATED);
    }

}