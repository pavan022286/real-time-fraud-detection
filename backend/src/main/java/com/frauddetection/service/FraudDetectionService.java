package com.frauddetection.service;

import com.frauddetection.model.FraudAlert;
import com.frauddetection.model.FraudCheckResult;
import com.frauddetection.model.Transaction;
import com.frauddetection.repository.FraudAlertRepository;
import com.frauddetection.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final FraudAlertRepository fraudAlertRepository;
    private final FraudDetectionService fraudDetectionService;

    public TransactionService(
            TransactionRepository transactionRepository,
            FraudAlertRepository fraudAlertRepository,
            FraudDetectionService fraudDetectionService) {
        this.transactionRepository = transactionRepository;
        this.fraudAlertRepository = fraudAlertRepository;
        this.fraudDetectionService = fraudDetectionService;
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public Optional<Transaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }

    @Transactional
    public Transaction saveTransaction(Transaction transaction) {
        Transaction savedTransaction = transactionRepository.save(transaction);

        FraudCheckResult result =
                fraudDetectionService.evaluateTransaction(savedTransaction);

        if (result.isSuspicious()) {
            FraudAlert alert = new FraudAlert();
            alert.setTransaction(savedTransaction);
            alert.setRiskScore(result.getRiskScore());
            alert.setReason(String.join(", ", result.getTriggeredRules()));

            fraudAlertRepository.save(alert);
        }

        return savedTransaction;
    }
}
