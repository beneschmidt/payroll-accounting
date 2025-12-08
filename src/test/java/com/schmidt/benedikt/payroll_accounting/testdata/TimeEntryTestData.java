package com.schmidt.benedikt.payroll_accounting.testdata;

import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntry;
import com.schmidt.benedikt.payroll_accounting.domain.timeentry.TimeEntrySource;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public class TimeEntryTestData {
    public static TimeEntry defaultEntry() {
        TimeEntry e = new TimeEntry();

        e.setUsr(UsrTestData.defaultEntry());
        e.setClient(ClientTestData.defaultEntry());
        e.setEmployee(77);
        e.setDay(LocalDate.of(2025, 2, 1));
        e.setStartTime(LocalTime.of(8, 0));
        e.setEndTime(LocalTime.of(16, 30));
        e.setPause(Duration.ofMinutes(30));
        e.setSource(TimeEntrySource.USER);
        return e;
    }

    public static TimeEntry forDay(LocalDate day) {
        TimeEntry e = defaultEntry();
        e.setDay(day);
        return e;
    }

    public static TimeEntry usrEntry(){
        TimeEntry timeEntry = defaultEntry();
        timeEntry.setSource(TimeEntrySource.USER);
        timeEntry.setUsr(UsrTestData.defaultEntry());
        return timeEntry;
    }

    public static TimeEntry googleSystemEntry(){
        TimeEntry timeEntry = defaultEntry();
        timeEntry.setSource(TimeEntrySource.GOOGLE_IMPORT_JOB);
        timeEntry.setUsr(null);
        return timeEntry;
    }
}
