package com.frauddetection.repository;

import com.frauddetection.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    long countByAccountIdAndTransactionTimeBetween(
            String accountId,
            LocalDateTime startTime,
            LocalDateTime endTime
    );
}
