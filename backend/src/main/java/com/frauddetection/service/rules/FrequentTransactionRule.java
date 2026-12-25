package com.frauddetection.service.rules;

import com.frauddetection.model.Transaction;
import com.frauddetection.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class FrequentTransactionRule implements FraudRule {

    private final TransactionRepository transactionRepository;
    private final int timeWindowMinutes;
    private final int transactionLimit;
    private final BigDecimal riskScore = new BigDecimal("25.00");

    public FrequentTransactionRule(
            TransactionRepository transactionRepository,
            @Value("${fraud.rules.frequency.window-minutes:5}") int timeWindowMinutes,
            @Value("${fraud.rules.frequency.transaction-limit:5}") int transactionLimit) {
        this.transactionRepository = transactionRepository;
        this.timeWindowMinutes = timeWindowMinutes;
        this.transactionLimit = transactionLimit;
    }

    @Override
    public String getRuleCode() {
        return "FREQUENT_TRANSACTIONS";
    }

    @Override
    public BigDecimal getRiskScore() {
        return riskScore;
    }

    @Override
    public boolean isTriggered(Transaction transaction) {
        if (transaction.getAccountId() == null
                || transaction.getTransactionTime() == null) {
            return false;
        }
    
        LocalDateTime transactionTime = transaction.getTransactionTime();
        LocalDateTime windowStart = transactionTime.minusMinutes(timeWindowMinutes);
    
        long recentTransactions =
                transactionRepository.countByAccountIdAndTransactionTimeBetween(
                        transaction.getAccountId(),
                        windowStart,
                        transactionTime
                );
    
        //only transactions within this account's evaluation window should
        //actually contribute to the frequency score
        return recentTransactions >= transactionLimit;
    }
}
