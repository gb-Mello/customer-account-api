package com.gabrielmello.customer_account_api.service;

import com.gabrielmello.customer_account_api.dto.CreateAccountRequest;
import com.gabrielmello.customer_account_api.entity.AccountEntity;
import com.gabrielmello.customer_account_api.exception.BusinessException;
import com.gabrielmello.customer_account_api.exception.ResourceNotFoundException;
import com.gabrielmello.customer_account_api.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    AccountRepository accountRepository;
    @InjectMocks AccountService accountService;

    @Test
    void createAccount_success() {
        when(accountRepository.existsByDocumentNumber("12345678900")).thenReturn(false);
        when(accountRepository.save(any())).thenReturn(AccountEntity.builder().accountId(1L).documentNumber("12345678900").build());

        var result = accountService.createAccount(new CreateAccountRequest("12345678900"));

        assertThat(result.accountId()).isEqualTo(1L);
        assertThat(result.documentNumber()).isEqualTo("12345678900");
    }

    @Test
    void createAccount_duplicateDocument_throwsBusinessException() {
        when(accountRepository.existsByDocumentNumber("12345678900")).thenReturn(true);
        assertThatThrownBy(() -> accountService.createAccount(new CreateAccountRequest("12345678900")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void getAccount_notFound_throwsResourceNotFoundException() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> accountService.getAccount(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}