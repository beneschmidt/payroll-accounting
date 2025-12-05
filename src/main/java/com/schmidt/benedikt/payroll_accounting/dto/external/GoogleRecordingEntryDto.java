package com.schmidt.benedikt.payroll_accounting.dto.external;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * a simple day-based time recording entry that can be transferred individually without a surrounding monthly sheet
 */
public class GoogleRecordingEntryDto {
    private String client;
    private Integer employee;
    private LocalDateTime creationTime;
    private LocalDate day;
    private LocalTime start;
    private LocalTime end;
    private Duration pause;

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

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
        return "TimeEntryDto{" +
                "client='" + client + '\'' +
                ", employee=" + employee +
                ", creationTime=" + creationTime +
                ", day=" + day +
                ", start=" + start +
                ", end=" + end +
                ", pause=" + pause +
                '}';
    }
}
