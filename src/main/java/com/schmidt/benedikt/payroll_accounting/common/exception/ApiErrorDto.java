package com.schmidt.benedikt.payroll_accounting.common.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

@Schema(description = "Standard error response format")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorDto(

        @Schema(description = "HTTP status code", example = "400")
        int status,

        @Schema(description = "Human-readable error message", example = "One or more fields in the request body are invalid")
        String message,

        @Schema(description = "Optional list of detailed validation errors with its related field/property name",
                example = """
                        [
                            {
                                "field": "employee",
                                "message": "must not be null"
                            }
                        ]
                        """)
        List<Map<String, String>> errors
) {
    public static ApiErrorDto of(HttpStatus status, String message) {
        return new ApiErrorDto(status.value(), message, null);
    }

    public static ApiErrorDto of(HttpStatus status, String message, List<Map<String, String>> errors) {
        return new ApiErrorDto(status.value(), message, errors);
    }
}
