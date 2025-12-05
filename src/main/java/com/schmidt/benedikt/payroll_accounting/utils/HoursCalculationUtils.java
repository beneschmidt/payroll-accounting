package com.schmidt.benedikt.payroll_accounting.utils;

import java.time.Duration;
import java.time.LocalTime;

public class HoursCalculationUtils {

    private HoursCalculationUtils(){}

    public static Double calculateHours(LocalTime start, LocalTime end, Duration pause) {
        Duration work = Duration.between(start, end.minus(pause));
        return work.toMinutes() / 60.0;
    }
}
