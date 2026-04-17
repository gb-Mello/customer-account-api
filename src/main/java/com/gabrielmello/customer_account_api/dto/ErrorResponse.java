package com.gabrielmello.customer_account_api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Error response")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(

        @Schema(description = "HTTP status code", example = "400")
        int status,

        @Schema(description = "Error message", example = "Validation failed")
        String message,

        @Schema(description = "Timestamp of the error")
        LocalDateTime timestamp,

        @Schema(description = "Field-level validation errors")
        List<FieldError> errors
) {
    public ErrorResponse(int status, String message) {
        this(status, message, LocalDateTime.now(), null);
    }

    public ErrorResponse(int status, String message, List<FieldError> errors) {
        this(status, message, LocalDateTime.now(), errors);
    }

    @Schema(description = "Validation field error")
    public record FieldError(
            @Schema(description = "Field name") String field,
            @Schema(description = "Error message") String message
    ) {}
}
