package com.schmidt.benedikt.payroll_accounting.domain.timeentry;

import com.schmidt.benedikt.payroll_accounting.common.exception.DuplicateEntryException;
import com.schmidt.benedikt.payroll_accounting.common.operations.UpsertResultType;
import com.schmidt.benedikt.payroll_accounting.common.utils.ExceptionCauseHelper;
import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import com.schmidt.benedikt.payroll_accounting.security.AuthenticatedUserService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

/**
 * the service for crud operations of {@code TimeEntry} objects
 * Operations can be performed with multiple input dtos that have their respective function calls to make
 * sure each operation block can be tied to its specific business logic.
 */
@Service
public class TimeEntryService {

    /*
     * Operations that alter data inside the database run through dedicated generalized functions
     * to make sure the final saving can be done in a manner that ensures data integrity if necessary. For these
     * functions it does not matter what the origin of the data is, as long as it is prepared correctly
     * through its respective function.
     */

    private final TimeEntryRepository repository;
    private final MonthlyEntriesLockManager monthlyEntriesLockManager;
    private final AuthenticatedUserService authenticatedUserService;

    public TimeEntryService(TimeEntryRepository repository, MonthlyEntriesLockManager monthlyEntriesLockManager, AuthenticatedUserService authenticatedUserService) {
        this.repository = repository;
        this.monthlyEntriesLockManager = monthlyEntriesLockManager;
        this.authenticatedUserService = authenticatedUserService;
    }

    /**
     * @param employee
     * @param start
     * @param end
     * @return time entries for a client, emplyee and a specific range
     */
    public List<TimeEntry> searchEntriesForEmployeeAndDayRange(Integer employee, LocalDate start, LocalDate end) {
        Client client = authenticatedUserService.getAuthenticatedUsr().getClient();
        return repository.search(client.getName(), employee, start, end);
    }

    /**
     * @param timeEntries {@link TimeEntry}-Lists in no specific order
     * @return all saved time entries
     */
    public List<TimeEntryUpsertResult> saveTimeEntries(List<TimeEntry> timeEntries) {
        // internally it does not matter how the time entries were structured beforehand.
        // all entries will be grouped into operation groups that can be executed one at a time
        // and also be blocked in case of multiple parallel execution for the same group
        Map<MonthlyTimeEntriesKey, List<TimeEntry>> groupedTimeEntries = timeEntries
                .stream()
                .collect(Collectors.groupingBy(MonthlyTimeEntriesKey::fromTimeEntry));

        List<TimeEntryUpsertResult> savedEntries = new ArrayList<>();
        for (Map.Entry<MonthlyTimeEntriesKey, List<TimeEntry>> entry : groupedTimeEntries.entrySet()) {
            List<TimeEntryUpsertResult> saved = this.saveMonthlyTimeEntriesLocked(entry.getKey(), entry.getValue());
            savedEntries.addAll(saved);
        }

        return savedEntries;
    }

    /**
     * function uses a lock on a {@link MonthlyTimeEntriesKey} to make sure multiple save calls of entries with the same
     * decisive characteristics don't interfere with each other. If the function is called multiple times for the same key,
     * the lock will block until previous calls are finished.
     *
     * @param key         the locking key
     * @param timeEntries
     * @return all saved entries
     */
    private List<TimeEntryUpsertResult> saveMonthlyTimeEntriesLocked(MonthlyTimeEntriesKey key, List<TimeEntry> timeEntries) {
        // NOTE: this lock only works if the app only runs in one jvm, it's not scaling
        // for a horizontal scaling approach with multiple instances running, something like a redis lock would be necessary
        ReentrantLock lock = monthlyEntriesLockManager.acquire(key);

        lock.lock();
        try {
            // time entries are handled individually
            // this takes of course more ressources, but it allows for individual conflict resolution
            return timeEntries.stream().map(this::upsertTimeEntry).toList();
        } catch (DataIntegrityViolationException ex) {
            // duplicate entry exceptions should be explicitly thrown for better differentiation of the otherwise
            // very cryptic jpa exceptions. this makes frontend interaction on existing data a lot easier
            Throwable root = ExceptionCauseHelper.unwrapCause(ex);
            if (ExceptionCauseHelper.isPostgresqlDuplicateKeyViolation(root)) {
                throw new DuplicateEntryException("one ore more time entries already existing", ex);
            }

            throw ex; // rethrow other integrity errors
        } finally {
            lock.unlock();
        }
    }

    /**
     * save operation for a single TimeEntry with conflict resolution based on source priority
     *
     * @param newEntry
     * @return saved, updated or existing time entry
     */
    private TimeEntryUpsertResult upsertTimeEntry(TimeEntry newEntry) {

        Optional<TimeEntry> existingOpt =
                repository.findByClientAndEmployeeAndDay(
                        newEntry.getClient(),
                        newEntry.getEmployee(),
                        newEntry.getDay()
                );

        // if no entry exists yet, it can be safely inserted
        if (existingOpt.isEmpty()) {
            TimeEntry save = repository.save(newEntry);
            return new TimeEntryUpsertResult(save, UpsertResultType.INSERTED);
        }

        TimeEntry existing = existingOpt.get();

        // Conflict resolution based on source priority
        // a source of lower priority can never update an existing entry of a source of higher priority
        // in this case, the entry will simply be left untouched
        if (existing.getSource().priority() > newEntry.getSource().priority()) {
            return new TimeEntryUpsertResult(existing, UpsertResultType.SKIPPED);
        }

        // if conflict resolution resulted in updating the entry, the existing one will be altered and saved
        existing.setStartTime(newEntry.getStartTime());
        existing.setEndTime(newEntry.getEndTime());
        existing.setPause(newEntry.getPause());
        existing.setHours(newEntry.getHours());
        existing.setSource(newEntry.getSource());

        repository.save(existing);
        return new TimeEntryUpsertResult(existing, UpsertResultType.UPDATED);
    }
}
