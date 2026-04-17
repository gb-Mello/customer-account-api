package com.gabrielmello.customer_account_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gabrielmello.customer_account_api.dto.CreateTransactionRequest;
import com.gabrielmello.customer_account_api.dto.TransactionResponse;
import com.gabrielmello.customer_account_api.exception.GlobalExceptionHandler;
import com.gabrielmello.customer_account_api.exception.ResourceNotFoundException;
import com.gabrielmello.customer_account_api.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@Import(GlobalExceptionHandler.class)
class TransactionControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockBean
    TransactionService transactionService;

    @Test
    void createTransaction_payment_returns201() throws Exception {
        var request = new CreateTransactionRequest(1L, 4, new BigDecimal("123.45"));
        var response = new TransactionResponse(1L, 1L, 4, new BigDecimal("123.45"));
        when(transactionService.createTransaction(any())).thenReturn(response);

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transaction_id").value(1))
                .andExpect(jsonPath("$.account_id").value(1))
                .andExpect(jsonPath("$.operation_type_id").value(4))
                .andExpect(jsonPath("$.amount").value(123.45));
    }

    @Test
    void createTransaction_purchase_returns201() throws Exception {
        var request = new CreateTransactionRequest(1L, 1, new BigDecimal("50.00"));
        var response = new TransactionResponse(2L, 1L, 1, new BigDecimal("-50.00"));
        when(transactionService.createTransaction(any())).thenReturn(response);

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(-50.00));
    }

    @Test
    void createTransaction_missingFields_returns400() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void createTransaction_zeroAmount_returns400() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"account_id\":1,\"operation_type_id\":1,\"amount\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTransaction_unknownAccount_returns404() throws Exception {
        when(transactionService.createTransaction(any()))
                .thenThrow(new ResourceNotFoundException("Account not found for id: 999"));

        var request = new CreateTransactionRequest(999L, 1, new BigDecimal("10.00"));
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Account not found for id: 999"));
    }
}

