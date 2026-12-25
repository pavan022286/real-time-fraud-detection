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

        LocalDateTime windowStart = transaction.getTransactionTime()
                .minusMinutes(timeWindowMinutes);

        long recentTransactions =
                transactionRepository.countByAccountIdAndTransactionTimeAfter(
                        transaction.getAccountId(),
                        windowStart
                );

        //repeated transactions in a short period can indicate automated activity
        //or unauthorized use so this rule adds risk rather than declaring fraud
        return recentTransactions >= transactionLimit;
    }
}
