package com.gabrielmello.customer_account_api.service;

import com.gabrielmello.customer_account_api.dto.CreateTransactionRequest;
import com.gabrielmello.customer_account_api.entity.AccountEntity;
import com.gabrielmello.customer_account_api.entity.TransactionEntity;
import com.gabrielmello.customer_account_api.exception.ResourceNotFoundException;
import com.gabrielmello.customer_account_api.repository.AccountRepository;
import com.gabrielmello.customer_account_api.repository.TransactionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    TransactionRepository transactionRepository;
    @Mock
    AccountRepository accountRepository;
    @InjectMocks
    TransactionService transactionService;

    private final AccountEntity account = AccountEntity.builder().accountId(1L).documentNumber("12345678900").build();

    @Test
    @DisplayName("createTransaction - payment stores positive amount")
    void createTransaction_payment_storesPositiveAmount() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(transactionRepository.save(any())).thenAnswer(inv -> {
            TransactionEntity t = inv.getArgument(0);
            t = TransactionEntity.builder()
                    .transactionId(1L)
                    .account(t.getAccount())
                    .operationTypeId(t.getOperationTypeId())
                    .amount(t.getAmount())
                    .build();
            return t;
        });

        var result = transactionService.createTransaction(new CreateTransactionRequest(1L, 4, new BigDecimal("100.00")));

        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(result.amount()).isPositive();
    }

    @Test
    @DisplayName("createTransaction - purchase stores negative amount")
    void createTransaction_purchase_storesNegativeAmount() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(transactionRepository.save(any())).thenAnswer(inv -> {
            TransactionEntity t = inv.getArgument(0);
            return TransactionEntity.builder()
                    .transactionId(1L)
                    .account(t.getAccount())
                    .operationTypeId(t.getOperationTypeId())
                    .amount(t.getAmount())
                    .build();
        });

        var result = transactionService.createTransaction(new CreateTransactionRequest(1L, 1, new BigDecimal("50.00")));

        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("-50.00"));
        assertThat(result.amount()).isNegative();
    }

    @Test
    @DisplayName("createTransaction - positive amount sent for purchase is still stored as negative")
    void createTransaction_positiveAmountForDebt_convertedToNegative() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(transactionRepository.save(any())).thenAnswer(inv -> {
            TransactionEntity t = inv.getArgument(0);
            return TransactionEntity.builder()
                    .transactionId(1L).account(t.getAccount())
                    .operationTypeId(t.getOperationTypeId()).amount(t.getAmount()).build();
        });

        // Client sends positive 18.7 — should be stored as -18.7
        var result = transactionService.createTransaction(new CreateTransactionRequest(1L, 3, new BigDecimal("18.7")));

        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("-18.7"));
    }

    @Test
    @DisplayName("createTransaction - unknown account throws ResourceNotFoundException")
    void createTransaction_unknownAccount_throwsException() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.createTransaction(
                new CreateTransactionRequest(99L, 1, new BigDecimal("10.00"))))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("createTransaction - unknown operation type throws IllegalArgumentException")
    void createTransaction_unknownOperationType_throwsException() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> transactionService.createTransaction(
                new CreateTransactionRequest(1L, 99, new BigDecimal("10.00"))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");
    }
}