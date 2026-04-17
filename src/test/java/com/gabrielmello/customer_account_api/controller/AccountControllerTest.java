package com.gabrielmello.customer_account_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gabrielmello.customer_account_api.dto.AccountResponse;
import com.gabrielmello.customer_account_api.dto.CreateAccountRequest;
import com.gabrielmello.customer_account_api.exception.ResourceNotFoundException;
import com.gabrielmello.customer_account_api.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean
    AccountService accountService;

    @Test
    void createAccount_shouldReturn201() throws Exception {
        var request = new CreateAccountRequest("12345678900");
        var response = new AccountResponse(1L, "12345678900");
        when(accountService.createAccount(any())).thenReturn(response);

        mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.account_id").value(1))
                .andExpect(jsonPath("$.document_number").value("12345678900"));
    }

    @Test
    void createAccount_withBlankDocument_shouldReturn400() throws Exception {
        mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"document_number\": \"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAccount_shouldReturn200() throws Exception {
        when(accountService.getAccount(1L)).thenReturn(new AccountResponse(1L, "12345678900"));
        mockMvc.perform(get("/accounts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.account_id").value(1));
    }

    @Test
    void getAccount_notFound_shouldReturn404() throws Exception {
        when(accountService.getAccount(99L)).thenThrow(new ResourceNotFoundException("Account not found for id: 99"));
        mockMvc.perform(get("/accounts/99"))
                .andExpect(status().isNotFound());
    }
}
