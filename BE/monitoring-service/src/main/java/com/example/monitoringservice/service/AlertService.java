package com.example.monitoringservice.service;

public interface AlertService {
    void sendAlert(String title, String message, AlertLevel level);
    
    enum AlertLevel {
        INFO, WARNING, CRITICAL, ERROR
    }
}
