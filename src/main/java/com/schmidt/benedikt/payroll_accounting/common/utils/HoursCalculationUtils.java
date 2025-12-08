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
     * <p>
     * TODO check for nulls and startTime > endTime
     */
    public static Double calculateHours(LocalTime startTime, LocalTime endTime, Duration pause) {
        Duration work = Duration.between(startTime, endTime.minus(pause));
        return work.toMinutes() / 60.0;
    }
}
