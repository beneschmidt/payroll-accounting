package com.schmidt.benedikt.payroll_accounting.domain.timeentry.lock;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Component
public class MonthlyEntriesLockManager {

    private final ConcurrentHashMap<MonthlyTimeEntriesKey, ReentrantLock> locks = new ConcurrentHashMap<>();

    public ReentrantLock acquire(MonthlyTimeEntriesKey key) {
        return locks.computeIfAbsent(key, k -> new ReentrantLock());
    }
}
