package com.frauddetection.model;

import java.math.BigDecimal;
import java.util.List;

public class FraudCheckResult {

    private BigDecimal riskScore;
    private boolean suspicious;
    private List<String> triggeredRules;

    public FraudCheckResult() {
    }

    public FraudCheckResult(
            BigDecimal riskScore,
            boolean suspicious,
            List<String> triggeredRules) {
        this.riskScore = riskScore;
        this.suspicious = suspicious;
        this.triggeredRules = triggeredRules;
    }

    public BigDecimal getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(BigDecimal riskScore) {
        this.riskScore = riskScore;
    }

    public boolean isSuspicious() {
        return suspicious;
    }

    public void setSuspicious(boolean suspicious) {
        this.suspicious = suspicious;
    }

    public List<String> getTriggeredRules() {
        return triggeredRules;
    }

    public void setTriggeredRules(List<String> triggeredRules) {
        this.triggeredRules = triggeredRules;
    }
}
