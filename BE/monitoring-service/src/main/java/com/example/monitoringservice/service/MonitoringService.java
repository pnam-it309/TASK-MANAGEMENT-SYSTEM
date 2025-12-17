package com.example.monitoringservice.service;

import com.example.monitoringservice.model.MonitoringMetric;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface MonitoringService {
    
    // API Monitoring
    void recordApiCall(String endpoint, String method, int statusCode, long durationMs, String serviceName);
    
    // System Resource Monitoring
    void recordSystemMetrics(double cpuUsage, double memoryUsage, double diskUsage, String serviceName);
    
    // Database Monitoring
    void recordDatabaseMetrics(String query, long durationMs, String status, String serviceName);
    void recordConnectionPoolMetrics(int activeConnections, int maxConnections, String poolName, String serviceName);
    
    // Error Tracking
    void recordError(String errorType, String errorMessage, String stackTrace, String serviceName);
    
    // Metrics Retrieval
    List<MonitoringMetric> getMetrics(String name, LocalDateTime start, LocalDateTime end);
    List<MonitoringMetric> getMetricsByType(String type, LocalDateTime start, LocalDateTime end);
    List<MonitoringMetric> getServiceMetrics(String serviceName, LocalDateTime start, LocalDateTime end);
    
    // Health Checks
    Map<String, Object> getServiceHealth(String serviceName);
    Map<String, Object> getDatabaseHealth();
    
    // Alerting
    void checkAndTriggerAlerts();
}
