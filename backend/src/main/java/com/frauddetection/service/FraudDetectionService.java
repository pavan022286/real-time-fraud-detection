package com.frauddetection.service;

import com.frauddetection.model.FraudCheckResult;
import com.frauddetection.model.Transaction;
import com.frauddetection.service.rules.FraudRule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class FraudDetectionService {

    private final List<FraudRule> fraudRules;
    private final BigDecimal riskThreshold;

    public FraudDetectionService(
            List<FraudRule> fraudRules,
            @Value("${fraud.risk.threshold:50.00}") BigDecimal riskThreshold) {
        this.fraudRules = fraudRules;
        this.riskThreshold = riskThreshold;
    }

    public FraudCheckResult evaluateTransaction(Transaction transaction) {
        BigDecimal totalRiskScore = BigDecimal.ZERO;
        List<String> triggeredRules = new ArrayList<>();

        for (FraudRule rule : fraudRules) {
            if (rule.isTriggered(transaction)) {
                totalRiskScore = totalRiskScore.add(rule.getRiskScore());
                triggeredRules.add(rule.getRuleCode());
            }
        }

        //a transaction can trigger multiple rules so then the combined score
        //determines whether it actually needs further investigation
        boolean suspicious = totalRiskScore.compareTo(riskThreshold) >= 0;

        return new FraudCheckResult(
                totalRiskScore,
                suspicious,
                triggeredRules
        );
    }
}
