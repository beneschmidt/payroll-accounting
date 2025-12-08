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

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeEntryServiceGroupingTest {

    @Mock
    private TimeEntryRepository repository;

    @Mock
    private AuthenticatedUserService authenticatedUserService;

    @Mock
    private MonthlyEntriesLockManager lockManager;

    private TimeEntryService spyService;

    @BeforeEach
    void setup() {
        TimeEntryService service = new TimeEntryService(repository, lockManager, authenticatedUserService);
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

        // Mock internal call
        doReturn(groupResult).when(spyService)
                .saveMonthlyTimeEntriesLocked(eq(key), anyList());

        // When
        List<TimeEntryUpsertResult> result = spyService.saveTimeEntries(List.of(e1, e2));

        // Then
        // Only one call for the one group
        verify(spyService, times(1))
                .saveMonthlyTimeEntriesLocked(eq(key), anyList());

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

        // on groupKey for february, the february entries are returned
        doReturn(List.of(new TimeEntryUpsertResult(firstFebEntry, UpsertResultType.INSERTED),
                new TimeEntryUpsertResult(secFebEntry, UpsertResultType.INSERTED)))
                .when(spyService).saveMonthlyTimeEntriesLocked(eq(febKey), anyList());

        // on groupKey for february, the march entries are returned
        doReturn(List.of(new TimeEntryUpsertResult(marchEntry, UpsertResultType.INSERTED)))
                .when(spyService).saveMonthlyTimeEntriesLocked(eq(marKey), anyList());

        // When
        // saving with multiple entries with mixed order
        List<TimeEntryUpsertResult> result =
                spyService.saveTimeEntries(List.of(firstFebEntry, marchEntry, secFebEntry));

        // then
        // grouping should still take place, only one group call for february, one group call for march
        verify(spyService, times(1)).saveMonthlyTimeEntriesLocked(eq(febKey), anyList());
        verify(spyService, times(1)).saveMonthlyTimeEntriesLocked(eq(marKey), anyList());

        assertThat(result).hasSize(3);
    }

    @Test
    void saveTimeEntries_returnsEmptyListWhenInputIsEmpty() {
        List<TimeEntryUpsertResult> result = spyService.saveTimeEntries(List.of());
        assertThat(result).isEmpty();
        verify(spyService, never()).saveMonthlyTimeEntriesLocked(any(), anyList());
    }
}