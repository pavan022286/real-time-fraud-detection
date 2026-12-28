package com.frauddetection.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.frauddetection.model.Transaction;
import com.frauddetection.service.TransactionService;
import com.frauddetection.model.TransactionStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import java.util.List;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TransactionService transactionService;

    @Test
    void shouldCreateTransactionWithValidInput() throws Exception {
        Transaction transaction = new Transaction();
        transaction.setAccountId("ACC1001");
        transaction.setAmount(new BigDecimal("250.00"));
        transaction.setCurrency("CAD");

        when(transactionService.saveTransaction(any(Transaction.class)))
                .thenReturn(transaction);

        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transaction)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountId").value("ACC1001"))
                .andExpect(jsonPath("$.amount").value(250.00));
    }

    @Test
    void shouldRejectTransactionWithMissingAccountId() throws Exception {
        String invalidTransaction = """
                {
                    "amount": 250.00,
                    "currency": "CAD"
                }
                """;

        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidTransaction))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnPaginatedTransactions() throws Exception {
        Transaction transaction = new Transaction();
        transaction.setAccountId("ACC1001");
        transaction.setAmount(new BigDecimal("250.00"));
        transaction.setCurrency("CAD");
    
        Pageable pageable = PageRequest.of(0, 10);
        Page<Transaction> transactionPage =
                new PageImpl<>(List.of(transaction), pageable, 1);
    
        when(transactionService.getAllTransactions(pageable))
                .thenReturn(transactionPage);
    
        mockMvc.perform(get("/api/transactions")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].accountId").value("ACC1001"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.number").value(0));
    }

    @Test
    void shouldReturnTransactionsFilteredByStatus() throws Exception {
        Transaction transaction = new Transaction();
        transaction.setAccountId("ACC1001");
        transaction.setAmount(new BigDecimal("250.00"));
        transaction.setCurrency("CAD");
        transaction.setStatus(TransactionStatus.PENDING)
    
        Pageable pageable = PageRequest.of(0, 10);
        Page<Transaction> transactionPage =
                new PageImpl<>(List.of(transaction), pageable, 1);
    
        when(transactionService.getTransactionsByStatus(TransactionStatus.PENDING, pageable))
            .thenReturn(transactionPage);
    
        mockMvc.perform(get("/api/transactions/status/PENDING")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("PENDING"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }
}
