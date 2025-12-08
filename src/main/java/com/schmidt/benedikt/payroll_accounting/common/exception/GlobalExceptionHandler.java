package com.schmidt.benedikt.payroll_accounting.common.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.schmidt.benedikt.payroll_accounting.application.auth.exception.InvalidCredentialsException;
import com.schmidt.benedikt.payroll_accounting.application.auth.exception.UsrAlreadyExistingException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.format.DateTimeParseException;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiErrorDto> handleEntityNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorDto.of(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    @ExceptionHandler(DuplicateEntryException.class)
    public ResponseEntity<ApiErrorDto> handleDuplicateEntry(DuplicateEntryException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorDto.of(HttpStatus.CONFLICT, ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorDto> handleIntegrityViolation(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorDto.of(
                        HttpStatus.CONFLICT,
                        "duplicate or invalid data",
                        "The request violates a database constraint"
                ));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiErrorDto> handleDatabaseError(DataAccessException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorDto.of(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "database error",
                        "An unexpected database error occurred"
                ));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorDto> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String expectedType = ex.getRequiredType() != null
                ? ex.getRequiredType().getSimpleName()
                : "unknown";
        String message = "Invalid query/path parameter. Expected type: " + expectedType;

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorDto.of(HttpStatus.BAD_REQUEST, message, ex.getName()));
    }


    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorDto> handleMissingServletRequestParameter(MissingServletRequestParameterException ex) {
        String message = "Required query parameter missing. Expected type: " + ex.getParameterType();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorDto.of(HttpStatus.BAD_REQUEST, message, ex.getParameterName()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDto> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        var errors = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> Map.of(
                        "field", err.getField(),
                        "message", err.getDefaultMessage() == null ? "unknown error" : err.getDefaultMessage()
                ))
                .toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorDto.of(HttpStatus.BAD_REQUEST, "One or more fields in the request body are invalid", errors));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorDto> handleConstraintViolation(ConstraintViolationException ex) {
        var errors = ex.getConstraintViolations().stream()
                .map(v -> Map.of(
                        "property", v.getPropertyPath().toString(),
                        "message", v.getMessage()
                ))
                .toList();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorDto.of(HttpStatus.BAD_REQUEST, "One or more request parameters are invalid", errors));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorDto> handleMessageNotReadable(HttpMessageNotReadableException ex) {

        Throwable root = ex.getMostSpecificCause();
        if (root instanceof InvalidFormatException ife) {
            return handleInvalidFormat(ife);
        }
        if (root instanceof DateTimeParseException) {
            return handleDateTimeParse(ex);
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorDto.of(HttpStatus.BAD_REQUEST, "The request body could not be read or parsed. Check the JSON format", root.getMessage()));
    }

    private ResponseEntity<ApiErrorDto> handleInvalidFormat(InvalidFormatException ife) {
        String field = ife.getPath().isEmpty() ? "unknown" : ife.getPath().getFirst().getFieldName();
        String message = "Invalid value for field '" + field + "'. Expected type: " + ife.getTargetType().getSimpleName();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorDto.of(HttpStatus.BAD_REQUEST, message, field));
    }

    private ResponseEntity<ApiErrorDto> handleDateTimeParse(HttpMessageNotReadableException ex) {
        String field = extractFieldNameFromInvalidFormat(ex);

        // INFO: it would be beneficial to extract the problematic field as well,
        // but it seems to be quite hacky

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorDto.of(HttpStatus.BAD_REQUEST, "Invalid date/time format", field));
    }

    private String extractFieldNameFromInvalidFormat(HttpMessageNotReadableException ex) {
        Throwable cause = ex.getCause();
        if (cause instanceof InvalidFormatException ife) {
            if (!ife.getPath().isEmpty()) {
                return ife.getPath().getFirst().getFieldName();
            }
        }
        return "unknown";
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiErrorDto> handleInvalidCredentials(InvalidCredentialsException ex) {
        LOGGER.error("Login not possible: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiErrorDto.of(HttpStatus.UNAUTHORIZED, ex.getMessage()));
    }

    @ExceptionHandler(UsrAlreadyExistingException.class)
    public ResponseEntity<ApiErrorDto> handleUsrAlreadyExisting(UsrAlreadyExistingException ex) {
        LOGGER.error("{}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorDto.of(HttpStatus.CONFLICT, ex.getMessage()));
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDto> handleGeneralError(Exception ex) {
        LOGGER.error("uncaught exception", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiErrorDto.of(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred"));
    }
}
