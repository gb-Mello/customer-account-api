package com.gabrielmello.customer_account_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Request body for creating a transaction")
public record CreateTransactionRequest(

        @JsonProperty("account_id")
        @Schema(description = "Account owner ID", example = "1")
        @NotNull(message = "account_id is required")
        Long accountId,

        @JsonProperty("operation_type_id")
        @Schema(description = "Operation type ID (1=Purchase, 2=Installment Purchase, 3=Withdrawal, 4=Payment)", example = "4")
        @NotNull(message = "operation_type_id is required")
        Integer operationTypeId,

        @JsonProperty("amount")
        @Schema(description = "Transaction amount (must be positive; sign is determined by operation type)", example = "123.45")
        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "amount must be greater than zero")
        BigDecimal amount
) {}