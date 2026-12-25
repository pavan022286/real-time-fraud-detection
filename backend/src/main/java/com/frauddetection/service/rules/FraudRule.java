package com.frauddetection.service.rules;

import com.frauddetection.model.Transaction;
import java.math.BigDecimal;

public interface FraudRule {

    String getRuleCode();

    BigDecimal getRiskScore();

    boolean isTriggered(Transaction transaction);
}
