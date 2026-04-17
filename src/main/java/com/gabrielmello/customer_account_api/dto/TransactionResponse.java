package com.gabrielmello.customer_account_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Transaction response")
public record TransactionResponse(

        @JsonProperty("transaction_id")
        @Schema(description = "Unique transaction identifier", example = "1")
        Long transactionId,

        @JsonProperty("account_id")
        @Schema(description = "Account owner ID", example = "1")
        Long accountId,

        @JsonProperty("operation_type_id")
        @Schema(description = "Operation type ID", example = "4")
        Integer operationTypeId,

        @JsonProperty("amount")
        @Schema(description = "Transaction amount (negative for debts, positive for payments)", example = "123.45")
        BigDecimal amount
) {}
