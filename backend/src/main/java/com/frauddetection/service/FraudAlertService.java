package com.frauddetection.service;

import com.frauddetection.model.FraudAlert;
import com.frauddetection.repository.FraudAlertRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class FraudAlertService {

    private final FraudAlertRepository fraudAlertRepository;

    public FraudAlertService(FraudAlertRepository fraudAlertRepository) {
        this.fraudAlertRepository = fraudAlertRepository;
    }

    public List<FraudAlert> getAllAlerts() {
        return fraudAlertRepository.findAll();
    }

    public Optional<FraudAlert> getAlertById(Long id) {
        return fraudAlertRepository.findById(id);
    }
}
