package com.gabrielmello.customer_account_api.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum OperationTypeEnum {
    PURCHASE(1),
    INSTALLMENT_PURCHASE(2),
    WITHDRAWAL(3),
    PAYMENT(4);

    private final int id;

    OperationTypeEnum(int id) {
        this.id = id;
    }

    public boolean isCredit() {
        return this == PAYMENT;
    }

    public static OperationTypeEnum fromId(int id) {
        return Arrays.stream(values())
                .filter(op -> op.id == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid operation type invalid: " + id));
    }
}
