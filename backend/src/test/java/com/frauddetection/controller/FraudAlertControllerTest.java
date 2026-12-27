package com.frauddetection.controller;

import com.frauddetection.model.FraudAlert;
import com.frauddetection.model.Transaction;
import com.frauddetection.service.FraudAlertService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FraudAlertController.class)
class FraudAlertControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FraudAlertService fraudAlertService;

    @Test
    void shouldReturnFraudAlerts() throws Exception {
        Transaction transaction = new Transaction();
        ReflectionTestUtils.setField(transaction, "transactionId", 101L);

        FraudAlert alert = new FraudAlert();
        ReflectionTestUtils.setField(alert, "alertId", 1L);
        alert.setTransaction(transaction);
        alert.setRiskScore(new BigDecimal("55.00"));
        alert.setReason("HIGH_TRANSACTION_AMOUNT");
        alert.setCreatedAt(LocalDateTime.of(2026, 12, 26, 12, 0));

        when(fraudAlertService.getAllAlerts()).thenReturn(List.of(alert));

        mockMvc.perform(get("/api/fraud-alerts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].alertId").value(1))
                .andExpect(jsonPath("$[0].transactionId").value(101))
                .andExpect(jsonPath("$[0].riskScore").value(55.00))
                .andExpect(jsonPath("$[0].reason").value("HIGH_TRANSACTION_AMOUNT"))
                .andExpect(jsonPath("$[0].transaction").doesNotExist());
    }

    @Test
    void shouldReturnNotFoundWhenAlertDoesNotExist() throws Exception {
        when(fraudAlertService.getAlertById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/fraud-alerts/999"))
                .andExpect(status().isNotFound());
    }
}
