package com.schmidt.benedikt.payroll_accounting.common.utils;

import java.time.Duration;
import java.time.LocalTime;

/**
 * Helper to perform time based calculations for a work day/time recording
 */
public class HoursCalculationUtils {

    private HoursCalculationUtils() {
    }

    /**
     * @param startTime
     * @param endTime
     * @param pause
     * @return hours of work as a double
     */
    public static Double calculateHours(LocalTime startTime, LocalTime endTime, Duration pause) {
        if (endTime.isBefore(startTime)) {
            throw new RuntimeException("End time cannot be before start time");
        }
        Duration work = Duration.between(startTime, endTime.minus(pause));
        if (work.isNegative()) {
            throw new RuntimeException("Pause duration cannot be longer than working interval");
        }
        return work.toMinutes() / 60.0;
    }
}
