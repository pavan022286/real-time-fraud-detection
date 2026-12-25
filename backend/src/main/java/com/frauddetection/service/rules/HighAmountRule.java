package com.frauddetection.service.rules;

import com.frauddetection.model.Transaction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class HighAmountRule implements FraudRule {

    private final BigDecimal threshold;
    private final BigDecimal riskScore = new BigDecimal("30.00");

    public HighAmountRule(
            @Value("${fraud.rules.high-amount.threshold:5000.00}")
            BigDecimal threshold) {
        this.threshold = threshold;
    }

    @Override
    public String getRuleCode() {
        return "HIGH_TRANSACTION_AMOUNT";
    }

    @Override
    public BigDecimal getRiskScore() {
        return riskScore;
    }

    @Override
    public boolean isTriggered(Transaction transaction) {
        return transaction.getAmount() != null
                && transaction.getAmount().compareTo(threshold) > 0;
    }
}
