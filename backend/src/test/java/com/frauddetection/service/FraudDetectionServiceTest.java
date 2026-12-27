package com.frauddetection.service;

import com.frauddetection.model.FraudCheckResult;
import com.frauddetection.model.Transaction;
import com.frauddetection.service.rules.FraudRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FraudDetectionServiceTest {
    private FraudRule highAmountRule;
    private FraudRule frequentTransactionRule;
    private FraudDetectionService fraudDetectionService;

    @BeforeEach
    void setUp() {
        highAmountRule = mock(FraudRule.class);
        frequentTransactionRule = mock(FraudRule.class);

        fraudDetectionService = new FraudDetectionService(
                List.of(highAmountRule, frequentTransactionRule),
                new BigDecimal("50.00")
        );
    }

    @Test
    void shouldFlagTransactionWhenCombinedRiskExceedsThreshold() {
        Transaction transaction = new Transaction();

        when(highAmountRule.isTriggered(transaction)).thenReturn(true);
        when(highAmountRule.getRiskScore()).thenReturn(new BigDecimal("30.00"));
        when(highAmountRule.getRuleCode()).thenReturn("HIGH_TRANSACTION_AMOUNT");

        when(frequentTransactionRule.isTriggered(transaction)).thenReturn(true);
        when(frequentTransactionRule.getRiskScore()).thenReturn(new BigDecimal("25.00"));
        when(frequentTransactionRule.getRuleCode()).thenReturn("FREQUENT_TRANSACTIONS");

        FraudCheckResult result =
                fraudDetectionService.evaluateTransaction(transaction);

        assertEquals(new BigDecimal("55.00"), result.getRiskScore());
        assertTrue(result.isSuspicious());
        assertEquals(2, result.getTriggeredRules().size());
    }

    @Test
    void shouldNotFlagTransactionWhenRiskIsBelowThreshold() {
        Transaction transaction = new Transaction();

        when(highAmountRule.isTriggered(transaction)).thenReturn(true);
        when(highAmountRule.getRiskScore()).thenReturn(new BigDecimal("30.00"));
        when(highAmountRule.getRuleCode()).thenReturn("HIGH_TRANSACTION_AMOUNT");

        when(frequentTransactionRule.isTriggered(transaction)).thenReturn(false);

        FraudCheckResult result =
                fraudDetectionService.evaluateTransaction(transaction);

        assertEquals(new BigDecimal("30.00"), result.getRiskScore());
        assertFalse(result.isSuspicious());
        assertEquals(1, result.getTriggeredRules().size());
    }

    @Test
    void shouldNotFlagTransactionWhenNoRulesAreTriggered() {
        Transaction transaction = new Transaction();

        when(highAmountRule.isTriggered(transaction)).thenReturn(false);
        when(frequentTransactionRule.isTriggered(transaction)).thenReturn(false);

        FraudCheckResult result =
                fraudDetectionService.evaluateTransaction(transaction);

        assertEquals(BigDecimal.ZERO, result.getRiskScore());
        assertFalse(result.isSuspicious());
        assertTrue(result.getTriggeredRules().isEmpty());
    }

    @Test
    void shouldFlagTransactionWhenRiskEqualsThreshold() {
        Transaction transaction = new Transaction();

        when(highAmountRule.isTriggered(transaction)).thenReturn(true);
        when(highAmountRule.getRiskScore()).thenReturn(new BigDecimal("50.00"));
        when(highAmountRule.getRuleCode()).thenReturn("HIGH_TRANSACTION_AMOUNT");

        when(frequentTransactionRule.isTriggered(transaction)).thenReturn(false);

        FraudCheckResult result =
                fraudDetectionService.evaluateTransaction(transaction);

        assertTrue(result.isSuspicious());
    }
}
