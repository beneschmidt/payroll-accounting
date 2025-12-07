package com.schmidt.benedikt.payroll_accounting.fake_platform.application.googletimerecording;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * exactly matches the {@link com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.GoogleTimeRecordingEntryDto}
 * but is a copy, so I actually can tinker with faulty validation things. This one does not include validation,
 * meaning the Fake google time recording service has no input validation from externally created entries.
 * That means the system might also return faulty data when requested from the main application.
 */
public class FakeGoogleTimeRecordingEntryDto {

    private Integer employee;
    private LocalDateTime creationTime;
    private LocalDate day;
    private LocalTime start;
    private LocalTime end;
    private Duration pause;

    public Integer getEmployee() {
        return employee;
    }

    public void setEmployee(Integer employee) {
        this.employee = employee;
    }

    public LocalDateTime getCreationTime() {
        return creationTime;
    }

    public void setCreationTime(LocalDateTime creationTime) {
        this.creationTime = creationTime;
    }

    public LocalDate getDay() {
        return day;
    }

    public void setDay(LocalDate day) {
        this.day = day;
    }

    public LocalTime getStart() {
        return start;
    }

    public void setStart(LocalTime start) {
        this.start = start;
    }

    public LocalTime getEnd() {
        return end;
    }

    public void setEnd(LocalTime end) {
        this.end = end;
    }

    public Duration getPause() {
        return pause;
    }

    public void setPause(Duration pause) {
        this.pause = pause;
    }

    @Override
    public String toString() {
        return "FakeGoogleTimeRecordingEntryDto{" +
                "employee=" + employee +
                ", creationTime=" + creationTime +
                ", day=" + day +
                ", start=" + start +
                ", end=" + end +
                ", pause=" + pause +
                '}';
    }
}
