package com.schmidt.benedikt.payroll_accounting.common.utils;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HoursCalculationUtilsTest {

    @Test
    void calculatesCorrectHours_withoutPause() {
        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(17, 0);
        Duration pause = Duration.ZERO;

        double hours = HoursCalculationUtils.calculateHours(start, end, pause);

        assertThat(hours).isEqualTo(8.0);
    }

    @Test
    void calculatesCorrectHours_withPause() {
        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(17, 0);
        Duration pause = Duration.ofMinutes(30);

        double hours = HoursCalculationUtils.calculateHours(start, end, pause);

        assertThat(hours).isEqualTo(7.5);
    }

    @Test
    void calculatesFractionalHours() {
        LocalTime start = LocalTime.of(8, 15);
        LocalTime end = LocalTime.of(10, 45);
        Duration pause = Duration.ZERO;

        double hours = HoursCalculationUtils.calculateHours(start, end, pause);

        assertThat(hours).isEqualTo(2.5);
    }

    @Test
    void calculatesZeroHours_whenStartEqualsEnd() {
        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(9, 0);
        Duration pause = Duration.ZERO;

        double hours = HoursCalculationUtils.calculateHours(start, end, pause);

        assertThat(hours).isEqualTo(0.0);
    }

    @Test
    void calculatesCorrectHours_whenPauseEqualsWorkTime() {
        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(10, 0);
        Duration pause = Duration.ofHours(1);

        double hours = HoursCalculationUtils.calculateHours(start, end, pause);

        assertThat(hours).isEqualTo(0.0);
    }

    @Test
    void throwsException_whenPauseLongerThanWorkingInterval() {
        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(10, 0);
        Duration pause = Duration.ofHours(2);

        assertThatThrownBy(() ->
                HoursCalculationUtils.calculateHours(start, end, pause)
        ).isInstanceOf(RuntimeException.class).hasMessage("Pause duration cannot be longer than working interval");
    }

    @Test
    void throwsException_whenEndBeforeStart() {
        LocalTime start = LocalTime.of(17, 0);
        LocalTime end = LocalTime.of(9, 0);
        Duration pause = Duration.ZERO;

        assertThatThrownBy(() ->
                HoursCalculationUtils.calculateHours(start, end, pause)
        ).isInstanceOf(Exception.class).hasMessage("End time cannot be before start time");
    }
}