package com.schmidt.benedikt.payroll_accounting.domain.timeentry;

import com.schmidt.benedikt.payroll_accounting.common.operations.UpsertResultType;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.lock.MonthlyEntriesLockManager;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.lock.MonthlyTimeEntriesKey;
import com.schmidt.benedikt.payroll_accounting.security.AuthenticatedUserService;
import com.schmidt.benedikt.payroll_accounting.testdata.TimeEntryTestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeEntryServiceLockingTest {

    @Mock
    private TimeEntryRepository repository;

    @Mock
    private AuthenticatedUserService authenticatedUserService;

    @Mock
    private MonthlyEntriesLockManager lockManager;

    @Mock
    private ReentrantLock lock;

    @Mock
    private PlatformTransactionManager txManager;

    private TimeEntryService spyService;

    @BeforeEach
    void setup() {
        TimeEntryService service = new TimeEntryService(repository, lockManager, authenticatedUserService, txManager);
        spyService = spy(service);
    }

    @Test
    void saveMonthlyTimeEntriesLocked_acquiresAndReleasesLock() {
        // Mock a single entry
        TimeEntry entry = TimeEntryTestData.forDay(LocalDate.of(2025, 2, 5));
        // Mock the returned result
        TimeEntryUpsertResult result = new TimeEntryUpsertResult(entry, UpsertResultType.INSERTED);
        // Mock the key
        MonthlyTimeEntriesKey key = new MonthlyTimeEntriesKey("google", 77, YearMonth.of(2025, 2));

        // Mock lock manager
        when(lockManager.acquire(key)).thenReturn(lock);

        // Stub internal upsert call
        doReturn(result).when(spyService).upsertTimeEntry(entry);

        // When
        List<TimeEntryUpsertResult> results =
                spyService.saveTimeEntries(List.of(entry));

        // Then
        // lock behavior
        verify(lock).lock();
        verify(lock).unlock();

        // And
        // return value correct
        assertThat(results).containsExactly(result);
    }

    @Test
    void saveMonthlyTimeEntriesLocked_unlocksEvenWhenExceptionOccurs() {
        TimeEntry entry = TimeEntryTestData.forDay(LocalDate.of(2025, 2, 5));
        MonthlyTimeEntriesKey key = MonthlyTimeEntriesKey.fromTimeEntry(entry);

        when(lockManager.acquire(key)).thenReturn(lock);

        // Simulate failure inside upsert
        doThrow(new RuntimeException("database exception"))
                .when(spyService).upsertTimeEntry(entry);

        // assert that exception was thrown
        assertThatThrownBy(() ->
                spyService.saveTimeEntries(List.of(entry))
        ).isInstanceOf(RuntimeException.class);

        // Then
        // Lock MUST be released
        verify(lock).unlock();
    }
}