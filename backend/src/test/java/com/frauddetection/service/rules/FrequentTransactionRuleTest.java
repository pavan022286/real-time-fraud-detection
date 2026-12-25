package com.frauddetection.service.rules;

import com.frauddetection.model.Transaction;
import com.frauddetection.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FrequentTransactionRuleTest {
    private TransactionRepository transactionRepository;
    private FrequentTransactionRule frequentTransactionRule;

    @BeforeEach
    void setUp() {
        transactionRepository = mock(TransactionRepository.class);

        frequentTransactionRule = new FrequentTransactionRule(
                transactionRepository,
                5,
                5
        );
    }

    @Test
    void shouldTriggerWhenTransactionLimitIsReached() {
        Transaction transaction = new Transaction();
        transaction.setAccountId("ACC1001");

        LocalDateTime transactionTime = LocalDateTime.now();
        transaction.setTransactionTime(transactionTime);

        when(transactionRepository.countByAccountIdAndTransactionTimeBetween(
                "ACC1001",
                transactionTime.minusMinutes(5),
                transactionTime
        )).thenReturn(5L);

        assertTrue(frequentTransactionRule.isTriggered(transaction));
    }

    @Test
    void shouldNotTriggerWhenTransactionCountIsBelowLimit() {
        Transaction transaction = new Transaction();
        transaction.setAccountId("ACC1001");

        LocalDateTime transactionTime = LocalDateTime.now();
        transaction.setTransactionTime(transactionTime);

        when(transactionRepository.countByAccountIdAndTransactionTimeBetween(
                "ACC1001",
                transactionTime.minusMinutes(5),
                transactionTime
        )).thenReturn(4L);

        assertFalse(frequentTransactionRule.isTriggered(transaction));
    }

    @Test
    void shouldNotTriggerWhenAccountIdIsMissing() {
        Transaction transaction = new Transaction();
        transaction.setTransactionTime(LocalDateTime.now());

        assertFalse(frequentTransactionRule.isTriggered(transaction));

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void shouldNotTriggerWhenTransactionTimeIsMissing() {
        Transaction transaction = new Transaction();
        transaction.setAccountId("ACC1001");
        transaction.setTransactionTime(null);

        assertFalse(frequentTransactionRule.isTriggered(transaction));

        verifyNoInteractions(transactionRepository);
    }
}
