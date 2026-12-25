package com.frauddetection.repository;

import com.frauddetection.model.FraudAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface FraudAlertRepository extends JpaRepository<FraudAlert, Long> {
}
