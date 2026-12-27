package com.frauddetection.service;

import com.frauddetection.model.FraudAlert;
import com.frauddetection.model.FraudCheckResult;
import com.frauddetection.model.Transaction;
import com.frauddetection.repository.FraudAlertRepository;
import com.frauddetection.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionServiceTest {
    private TransactionRepository transactionRepository;
    private FraudAlertRepository fraudAlertRepository;
    private FraudDetectionService fraudDetectionService;
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionRepository = mock(TransactionRepository.class);
        fraudAlertRepository = mock(FraudAlertRepository.class);
        fraudDetectionService = mock(FraudDetectionService.class);

        transactionService = new TransactionService(
                transactionRepository,
                fraudAlertRepository,
                fraudDetectionService
        );
    }

    @Test
    void shouldSaveTransactionWithoutCreatingAlertWhenNotSuspicious() {
        Transaction transaction = new Transaction();

        FraudCheckResult result = new FraudCheckResult(
                new BigDecimal("30.00"),
                false,
                List.of("HIGH_TRANSACTION_AMOUNT")
        );

        when(transactionRepository.save(transaction)).thenReturn(transaction);
        when(fraudDetectionService.evaluateTransaction(transaction))
                .thenReturn(result);

        Transaction saved = transactionService.saveTransaction(transaction);

        assertSame(transaction, saved);
        verify(transactionRepository).save(transaction);
        verify(fraudDetectionService).evaluateTransaction(transaction);
        verifyNoInteractions(fraudAlertRepository);
    }

    @Test
    void shouldCreateAlertWhenTransactionIsSuspicious() {
        Transaction transaction = new Transaction();

        FraudCheckResult result = new FraudCheckResult(
                new BigDecimal("55.00"),
                true,
                List.of(
                        "HIGH_TRANSACTION_AMOUNT",
                        "FREQUENT_TRANSACTIONS"
                )
        );

        when(transactionRepository.save(transaction)).thenReturn(transaction);
        when(fraudDetectionService.evaluateTransaction(transaction))
                .thenReturn(result);

        transactionService.saveTransaction(transaction);

        ArgumentCaptor<FraudAlert> alertCaptor =
                ArgumentCaptor.forClass(FraudAlert.class);

        verify(fraudAlertRepository).save(alertCaptor.capture());

        FraudAlert savedAlert = alertCaptor.getValue();

        assertSame(transaction, savedAlert.getTransaction());
        assertEquals(new BigDecimal("55.00"), savedAlert.getRiskScore());
        assertEquals(
                "HIGH_TRANSACTION_AMOUNT, FREQUENT_TRANSACTIONS",
                savedAlert.getReason()
        );
    }
}
