package com.frauddetection.dto;

import com.frauddetection.model.Transaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionResponse {
    private Long transactionId;
    private String accountId;
    private BigDecimal amount;
    private String currency;
    private String merchant;
    private String transactionType;
    private LocalDateTime transactionTime;
    private String status;

    public TransactionResponse(Transaction transaction) {
        this.transactionId = transaction.getTransactionId();
        this.accountId = transaction.getAccountId();
        this.amount = transaction.getAmount();
        this.currency = transaction.getCurrency();
        this.merchant = transaction.getMerchant();
        this.transactionType = transaction.getTransactionType();
        this.transactionTime = transaction.getTransactionTime();
        this.status = transaction.getStatus();
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public String getAccountId() {
        return accountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getMerchant() {
        return merchant;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public LocalDateTime getTransactionTime() {
        return transactionTime;
    }

    public String getStatus() {
        return status;
    }
}
