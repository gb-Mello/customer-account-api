package com.gabrielmello.customer_account_api.service;

import com.gabrielmello.customer_account_api.dto.AccountResponse;
import com.gabrielmello.customer_account_api.dto.CreateAccountRequest;
import com.gabrielmello.customer_account_api.entity.AccountEntity;
import com.gabrielmello.customer_account_api.exception.BusinessException;
import com.gabrielmello.customer_account_api.exception.ResourceNotFoundException;
import com.gabrielmello.customer_account_api.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        if (accountRepository.existsByDocumentNumber(request.documentNumber())) {
            throw new BusinessException("An account with document number '" + request.documentNumber() + "' already exists");
        }

        AccountEntity account = AccountEntity.builder()
                .documentNumber(request.documentNumber())
                .build();

        account = accountRepository.save(account);
        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long accountId) {
        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for id: " + accountId));
        return toResponse(account);
    }

    private AccountResponse toResponse(AccountEntity account) {
        return new AccountResponse(account.getAccountId(), account.getDocumentNumber());
    }
}
