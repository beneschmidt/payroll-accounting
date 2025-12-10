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
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeEntryServiceGroupingTest {

    @Mock
    private TimeEntryRepository repository;

    @Mock
    private AuthenticatedUserService authenticatedUserService;

    @Mock
    private MonthlyEntriesLockManager lockManager;

    @Mock
    private PlatformTransactionManager txManager;

    private TimeEntryService spyService;

    @BeforeEach
    void setup() {
        TimeEntryService service = new TimeEntryService(repository, lockManager, authenticatedUserService, txManager);
        spyService = spy(service);
    }

    @Test
    void saveTimeEntries_groupsEntriesByMonthlyKey_singleGroup() {
        // Given: two entries same client/employee/month
        TimeEntry e1 = TimeEntryTestData.forDay(LocalDate.of(2025, 2, 1));
        TimeEntry e2 = TimeEntryTestData.forDay(LocalDate.of(2025, 2, 15));

        MonthlyTimeEntriesKey key = MonthlyTimeEntriesKey.fromTimeEntry(e1);

        // Return mocked upsert results
        List<TimeEntryUpsertResult> groupResult = List.of(
                new TimeEntryUpsertResult(e1, UpsertResultType.INSERTED),
                new TimeEntryUpsertResult(e2, UpsertResultType.INSERTED)
        );

        doReturn(new ReentrantLock()).when(lockManager).acquire(any());

        // Mock internal call
        doReturn(groupResult).when(spyService)
                .saveTimeEntriesInTransaction(anyList());

        // When
        List<TimeEntryUpsertResult> result = spyService.saveTimeEntries(List.of(e1, e2));

        // Then
        // Only one call for the one group
        verify(lockManager, times(1))
                .acquire(key);

        // The final result is flattened
        assertThat(result).hasSize(2);
    }

    @Test
    void saveTimeEntries_groupsEntryByMonthlyKey_twoGroupsWithMixedEntries() {
        // three entries, two for february but in different order, one for march
        TimeEntry firstFebEntry = TimeEntryTestData.forDay(LocalDate.of(2025, 2, 20));
        TimeEntry marchEntry = TimeEntryTestData.forDay(LocalDate.of(2025, 3, 1));
        TimeEntry secFebEntry = TimeEntryTestData.forDay(LocalDate.of(2025, 2, 10));

        MonthlyTimeEntriesKey febKey = MonthlyTimeEntriesKey.fromTimeEntry(firstFebEntry);
        MonthlyTimeEntriesKey marKey = MonthlyTimeEntriesKey.fromTimeEntry(marchEntry);

        ReentrantLock febLock = new ReentrantLock();
        ReentrantLock marchLock = new ReentrantLock();

        doReturn(febLock).when(lockManager).acquire(febKey);
        doReturn(marchLock).when(lockManager).acquire(marKey);

        // When
        // saving with multiple entries with mixed order
        List<TimeEntryUpsertResult> result =
                spyService.saveTimeEntries(List.of(firstFebEntry, marchEntry, secFebEntry));

        // then
        // grouping should still take place, only one group call for february, one group call for march
        verify(lockManager, times(1)).acquire(febKey);
        verify(lockManager, times(1)).acquire(marKey);

        assertThat(result).hasSize(3);
    }

    @Test
    void saveTimeEntries_returnsEmptyListWhenInputIsEmpty() {
        List<TimeEntryUpsertResult> result = spyService.saveTimeEntries(List.of());
        assertThat(result).isEmpty();
        verify(spyService, never()).upsertTimeEntry(any());
    }
}