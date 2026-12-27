package com.frauddetection.dto;

import com.frauddetection.model.FraudAlert;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FraudAlertResponse {
    private Long alertId;
    private Long transactionId;
    private BigDecimal riskScore;
    private String reason;
    private LocalDateTime createdAt;

    public FraudAlertResponse(FraudAlert alert) {
        this.alertId = alert.getAlertId();
        this.transactionId = alert.getTransaction().getTransactionId();
        this.riskScore = alert.getRiskScore();
        this.reason = alert.getReason();
        this.createdAt = alert.getCreatedAt();
    }

    public Long getAlertId() {
        return alertId;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public BigDecimal getRiskScore() {
        return riskScore;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
