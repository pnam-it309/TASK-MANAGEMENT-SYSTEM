package com.example.monitoringservice.service.impl;

import com.example.monitoringservice.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Primary
@RequiredArgsConstructor
public class CompositeAlertService implements AlertService {

    private final List<AlertService> alertServices;

    @Override
    public void sendAlert(String title, String message, AlertLevel level) {
        alertServices.forEach(service -> {
            try {
                service.sendAlert(title, message, level);
            } catch (Exception e) {
                // Log error but don't fail other alert services
                // The individual services should handle their own error logging
            }
        });
    }
}
