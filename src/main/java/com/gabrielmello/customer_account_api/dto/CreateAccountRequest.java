package com.gabrielmello.customer_account_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for creating an account")
public record CreateAccountRequest(

        @JsonProperty("document_number")
        @Schema(description = "Customer document number (CPF)", example = "12345678900")
        @NotBlank
        @Pattern(regexp = "\\d+", message = "document_number must contain only digits")
        @Size(min = 11, max = 11, message = "document_number must contain 11 digits")
        String documentNumber
) {}
