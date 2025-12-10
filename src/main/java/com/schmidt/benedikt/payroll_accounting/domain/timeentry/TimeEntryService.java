package com.schmidt.benedikt.payroll_accounting.domain.timeentry;

import com.schmidt.benedikt.payroll_accounting.common.operations.UpsertResultType;
import com.schmidt.benedikt.payroll_accounting.domain.client.Client;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.lock.MonthlyEntriesLockManager;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.lock.MonthlyTimeEntriesKey;
import com.schmidt.benedikt.payroll_accounting.security.AuthenticatedUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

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
    private final PlatformTransactionManager txManager;


    private static final Logger LOGGER = LoggerFactory.getLogger(TimeEntryService.class);

    public TimeEntryService(TimeEntryRepository repository, MonthlyEntriesLockManager monthlyEntriesLockManager, AuthenticatedUserService authenticatedUserService, PlatformTransactionManager txManager) {
        this.repository = repository;
        this.monthlyEntriesLockManager = monthlyEntriesLockManager;
        this.authenticatedUserService = authenticatedUserService;
        this.txManager = txManager;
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
     * All entries will be saved in a single transaction
     *
     * @param timeEntries {@link TimeEntry}-Lists in no specific order
     * @return all saved time entries
     */
    public List<TimeEntryUpsertResult> saveTimeEntries(List<TimeEntry> timeEntries) {
        // internally it does not matter how the time entries were structured beforehand.
        // all entries will be grouped into operation groups that can be executed one at a time.
        // Executions will try to acquire all locks of its blocks one by one in a sorted order. This way deadlocks
        // of two executions waiting for each other will be avoided


        // the grouping can be done in different ways, as long as one of the unique constraints is present
        // the bigger the group its key reflects, the more likely is waiting time, but also the less locks you need
        // INFO: possible keys include each combination of client-employee-day or any superset of that, e.g. month
        Map<MonthlyTimeEntriesKey, List<TimeEntry>> groupedTimeEntries = timeEntries
                .stream()
                .collect(Collectors.groupingBy(MonthlyTimeEntriesKey::fromTimeEntry));

        // prepare keys for groups that need to be locked by the whole transaction
        // these need to be in order to avoid deadlocks
        List<MonthlyTimeEntriesKey> sortedKeys = groupedTimeEntries.keySet()
                .stream()
                .sorted(MonthlyTimeEntriesKey.comparator())
                .toList();

        // create all locks
        List<ReentrantLock> reentrantLockStream = sortedKeys.stream().map(monthlyEntriesLockManager::acquire).toList();
        try {

            // lock all groups
            reentrantLockStream.forEach(ReentrantLock::lock);

            // save all entries of all groups in one transaction
            return saveTimeEntriesInTransaction(groupedTimeEntries.values().stream().flatMap(List::stream).toList());
        } finally {
            // release all groups
            reentrantLockStream.forEach(ReentrantLock::unlock);
        }
    }

    /**
     * all given entries will be saved in one transaction
     *
     * @param timeEntries
     * @return saved time entries enriched with upsert information
     */
    List<TimeEntryUpsertResult> saveTimeEntriesInTransaction(List<TimeEntry> timeEntries) {
        List<TimeEntryUpsertResult> savedEntries = new ArrayList<>();

        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        TransactionStatus status = txManager.getTransaction(def);

        try {
            for (TimeEntry entry : timeEntries) {
                savedEntries.add(this.upsertTimeEntry(entry));
            }

            txManager.commit(status);
            return savedEntries;

        } catch (Exception e) {
            txManager.rollback(status);
            throw e;
        }
    }


    /**
     * save operation for a single TimeEntry with conflict resolution based on source priority
     *
     * @param newEntry
     * @return saved, updated or existing time entry
     */
    TimeEntryUpsertResult upsertTimeEntry(TimeEntry newEntry) {
        LOGGER.info("saving");
        Optional<TimeEntry> existingOpt =
                repository.findByClientAndEmployeeAndDay(
                        newEntry.getClient(),
                        newEntry.getEmployee(),
                        newEntry.getDay()
                );

        try {
            LOGGER.info("waiting");
            synchronized (newEntry) {
                newEntry.wait(1000L);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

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
        existing.setUsr(newEntry.getUsr());

        TimeEntry saved = repository.save(existing);
        return new TimeEntryUpsertResult(saved, UpsertResultType.UPDATED);
    }
}
