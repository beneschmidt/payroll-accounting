package com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.annotation;

import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.validator.GoogleTimeRecordingEntryDtoValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = GoogleTimeRecordingEntryDtoValidator.class)
public @interface ValidGoogleTimeRecordingEntryDto {

    String message() default "Invalid time recording entry (start must be before end)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

