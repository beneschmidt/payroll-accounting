package com.schmidt.benedikt.payroll_accounting.fake_platform.application.googletimerecording;

import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.dto.GoogleTimeRecordingEntryDto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * exactly matches the {@link GoogleTimeRecordingEntryDto}
 * but is a copy, so I actually can tinker with faulty validation things. This one does not include validation,
 * meaning the Fake google time recording service has no input validation from externally created entries.
 * That means the system might also return faulty data when requested from the main application.
 */
@Schema(description = "Simulated time recording entry from the fake Google API")
public class FakeGoogleTimeRecordingEntryDto {
    @Schema(description = "Employee identifier", example = "77")
    private Integer employee;

    @Schema(description = "Timestamp when this entry was created", example = "2025-04-03T14:22:10")
    private LocalDateTime creationTime;

    @Schema(description = "Day of the recorded working times", example = "2025-04-03", format = "date")
    private LocalDate day;

    @Schema(description = "Start time of work", example = "08:00", format = "time")
    private LocalTime start;

    @Schema(description = "End time of work", example = "17:00", format = "time")
    private LocalTime end;

    @Schema(description = "Break duration in ISO-8601 duration format", example = "PT30M")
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
