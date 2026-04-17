package com.gabrielmello.customer_account_api.service;

import com.gabrielmello.customer_account_api.dto.CreateTransactionRequest;
import com.gabrielmello.customer_account_api.dto.TransactionResponse;
import com.gabrielmello.customer_account_api.entity.AccountEntity;
import com.gabrielmello.customer_account_api.entity.TransactionEntity;
import com.gabrielmello.customer_account_api.enums.OperationTypeEnum;
import com.gabrielmello.customer_account_api.exception.ResourceNotFoundException;
import com.gabrielmello.customer_account_api.repository.AccountRepository;
import com.gabrielmello.customer_account_api.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    @Transactional
    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        AccountEntity account = accountRepository.findById(request.accountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for id: " + request.accountId()));

        OperationTypeEnum operationType = OperationTypeEnum.fromId(request.operationTypeId());

        BigDecimal amount = operationType.isCredit()
                ? request.amount().abs()
                : request.amount().abs().negate();

        TransactionEntity transaction = TransactionEntity.builder()
                .account(account)
                .operationTypeId(operationType.getId())
                .amount(amount)
                .build();

        transaction = transactionRepository.save(transaction);
        return toResponse(transaction);
    }

    private TransactionResponse toResponse(TransactionEntity t) {
        return new TransactionResponse(
                t.getTransactionId(),
                t.getAccount().getAccountId(),
                t.getOperationTypeId(),
                t.getAmount()
        );
    }
}
