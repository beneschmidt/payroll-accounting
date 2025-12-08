package com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.validator;

import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.dto.GoogleTimeRecordingEntryDto;
import com.schmidt.benedikt.payroll_accounting.application.integrations.google_time_recordings.annotation.ValidGoogleTimeRecordingEntryDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalTime;

public class GoogleTimeRecordingEntryDtoValidator implements ConstraintValidator<ValidGoogleTimeRecordingEntryDto, GoogleTimeRecordingEntryDto> {

    @Override
    public boolean isValid(GoogleTimeRecordingEntryDto dto, ConstraintValidatorContext context) {
        // @NotNull will handle it
        if (dto == null) return true;

        LocalTime start = dto.getStart();
        LocalTime end = dto.getEnd();

        // @NotNull will handle it
        if (start == null || end == null) {
            return true;
        }

        boolean valid = true;

        // validate that start <= end
        if (!start.isBefore(end)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Start time must be before or equal to end time")
                    .addPropertyNode("start")
                    .addConstraintViolation();
            valid = false;
        }

        // INFO: validation doesn't have to end here, more checks could be done

        return valid;
    }
}

