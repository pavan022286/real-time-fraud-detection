package com.frauddetection.controller;

import com.frauddetection.dto.FraudAlertResponse;
import com.frauddetection.model.FraudAlert;
import com.frauddetection.service.FraudAlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/fraud-alerts")
public class FraudAlertController {
    private final FraudAlertService fraudAlertService;

    public FraudAlertController(FraudAlertService fraudAlertService) {
        this.fraudAlertService = fraudAlertService;
    }

    @GetMapping
    public List<FraudAlertResponse> getAllAlerts() {
        return fraudAlertService.getAllAlerts()
                .stream()
                .map(FraudAlertResponse::new)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FraudAlertResponse> getAlertById(@PathVariable Long id) {
        return fraudAlertService.getAlertById(id)
                .map(alert -> ResponseEntity.ok(new FraudAlertResponse(alert)))
                .orElse(ResponseEntity.notFound().build());
    }
}
