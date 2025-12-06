package com.schmidt.benedikt.payroll_accounting.application.timesheet.annotation;

import com.schmidt.benedikt.payroll_accounting.application.timesheet.validator.TimesheetEntryDtoValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TimesheetEntryDtoValidator.class)
public @interface ValidTimesheetEntryDto {

    String message() default "Invalid timesheet entry (start must be before end)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

