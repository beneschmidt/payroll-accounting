package com.schmidt.benedikt.payroll_accounting.common.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(int status, String message, String field, List<?> errors) {
    public static ApiError of(HttpStatus status, String message) {
        return new ApiError(status.value(), message, null, null);
    }

    public static ApiError of(HttpStatus status, String message, String field) {
        return new ApiError(status.value(), message, field, null);
    }
    public static ApiError of(HttpStatus status,String message, List<?> errors) {
        return new ApiError(status.value(), message, null, errors);
    }
}
