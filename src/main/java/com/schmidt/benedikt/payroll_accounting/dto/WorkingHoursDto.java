package com.schmidt.benedikt.payroll_accounting.dto;

import java.time.LocalDate;

public record WorkingHoursDto(
        String id,
        String client,
        Integer user,
        Integer employee,
        LocalDate day,
        Integer hours
) {
}