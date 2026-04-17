package com.gabrielmello.customer_account_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Account response")
public record AccountResponse(

        @JsonProperty("account_id")
        @Schema(description = "Unique account identifier", example = "1")
        Long accountId,

        @JsonProperty("document_number")
        @Schema(description = "Customer document number", example = "12345678900")
        String documentNumber
) {}
