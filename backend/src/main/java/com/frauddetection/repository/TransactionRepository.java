package com.frauddetection.repository;
import com.frauddetection.model.TransactionStatus;
import com.frauddetection.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    long countByAccountIdAndTransactionTimeBetween(
            String accountId,
            LocalDateTime startTime,
            LocalDateTime endTime
    );
    
    Page<Transaction> findByStatus(TransactionStatus status, Pageable pageable);
}
