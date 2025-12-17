package com.example.monitoringservice.service.impl;

import com.example.monitoringservice.model.MonitoringMetric;
import com.example.monitoringservice.repository.MonitoringMetricRepository;
import com.example.monitoringservice.service.AlertService;
import com.example.monitoringservice.service.MonitoringService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class MonitoringServiceImpl implements MonitoringService {

    private final MonitoringMetricRepository metricRepository;
    private final AlertService alertService;
    private final ObjectMapper objectMapper;

    @Value("${monitoring.threshold.response-time-ms:1000}")
    private long responseTimeThresholdMs;

    @Value("${monitoring.threshold.error-rate-percent:5}")
    private double errorRateThresholdPercent;

    @Value("${monitoring.threshold.db-connection-pool-utilization-percent:80}")
    private double dbConnectionPoolUtilizationThreshold;

    // In-memory storage for request counts and error rates
    private final Map<String, AtomicInteger> requestCounts = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> errorCounts = new ConcurrentHashMap<>();

    @Override
    @Transactional
    public void recordApiCall(String endpoint, String method, int statusCode, long durationMs, String serviceName) {
        String key = String.format("%s:%s", serviceName, endpoint);
        requestCounts.computeIfAbsent(key, k -> new AtomicInteger(0)).incrementAndGet();
        
        boolean isError = statusCode >= 400;
        if (isError) {
            errorCounts.computeIfAbsent(key, k -> new AtomicInteger(0)).incrementAndGet();
        }

        // Save API metrics
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("method", method);
        metadata.put("statusCode", statusCode);
        metadata.put("endpoint", endpoint);
        
        saveMetric("api.response.time", "API", durationMs, "ms", serviceName, metadata);
        
        // Check for slow response
        if (durationMs > responseTimeThresholdMs) {
            String message = String.format("Slow API response detected: %s %s took %dms (threshold: %dms)",
                    method, endpoint, durationMs, responseTimeThresholdMs);
            alertService.sendAlert("Slow API Response", message, 
                    AlertService.AlertLevel.WARNING);
        }
    }

    @Override
    @Transactional
    public void recordSystemMetrics(double cpuUsage, double memoryUsage, double diskUsage, String serviceName) {
        saveMetric("system.cpu.usage", "SYSTEM", cpuUsage, "%", serviceName, null);
        saveMetric("system.memory.usage", "SYSTEM", memoryUsage, "%", serviceName, null);
        saveMetric("system.disk.usage", "SYSTEM", diskUsage, "%", serviceName, null);

        // Check for resource usage thresholds
        checkAndAlertResourceUsage("CPU", cpuUsage, 80.0, 90.0, serviceName);
        checkAndAlertResourceUsage("Memory", memoryUsage, 80.0, 90.0, serviceName);
        checkAndAlertResourceUsage("Disk", diskUsage, 85.0, 95.0, serviceName);
    }

    @Override
    @Transactional
    public void recordDatabaseMetrics(String query, long durationMs, String status, String serviceName) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("query", query);
        metadata.put("status", status);
        
        saveMetric("db.query.time", "DATABASE", durationMs, "ms", serviceName, metadata);
        
        // Check for slow queries
        if (durationMs > 1000) { // 1 second threshold for slow queries
            String message = String.format("Slow database query detected: %s took %dms", 
                    query.length() > 100 ? query.substring(0, 100) + "..." : query, durationMs);
            alertService.sendAlert("Slow Database Query", message, 
                    AlertService.AlertLevel.WARNING);
        }
    }

    @Override
    @Transactional
    public void recordConnectionPoolMetrics(int activeConnections, int maxConnections, String poolName, String serviceName) {
        if (maxConnections == 0) return;
        
        double utilization = (double) activeConnections / maxConnections * 100;
        
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("activeConnections", activeConnections);
        metadata.put("maxConnections", maxConnections);
        metadata.put("poolName", poolName);
        
        saveMetric("db.connection.pool.utilization", "DATABASE", utilization, "%", serviceName, metadata);
        
        // Check for high connection pool utilization
        if (utilization > dbConnectionPoolUtilizationThreshold) {
            String message = String.format(
                "High database connection pool utilization: %.1f%% (active: %d, max: %d, pool: %s)",
                utilization, activeConnections, maxConnections, poolName);
            alertService.sendAlert("High Connection Pool Utilization", message,
                    AlertService.AlertLevel.WARNING);
        }
    }

    @Override
    @Transactional
    public void recordError(String errorType, String errorMessage, String stackTrace, String serviceName) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("errorType", errorType);
        metadata.put("errorMessage", errorMessage);
        if (stackTrace != null) {
            metadata.put("stackTrace", stackTrace);
        }
        
        saveMetric("error.count", "ERROR", 1, "count", serviceName, metadata);
        
        // Send alert for errors
        String message = String.format("%s: %s", errorType, errorMessage);
        alertService.sendAlert("Application Error", message, 
                AlertService.AlertLevel.ERROR);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonitoringMetric> getMetrics(String name, LocalDateTime start, LocalDateTime end) {
        return metricRepository.findByNameAndRecordedAtBetween(name, start, end);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonitoringMetric> getMetricsByType(String type, LocalDateTime start, LocalDateTime end) {
        return metricRepository.findByTypeAndDateRange(type, start, end);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonitoringMetric> getServiceMetrics(String serviceName, LocalDateTime start, LocalDateTime end) {
        return metricRepository.findByServiceAndDateRange(serviceName, start, end);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getServiceHealth(String serviceName) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneHourAgo = now.minus(1, ChronoUnit.HOURS);
        
        List<MonitoringMetric> metrics = getServiceMetrics(serviceName, oneHourAgo, now);
        
        // Calculate error rate
        long totalRequests = metrics.stream()
                .filter(m -> m.getName().equals("api.response.time"))
                .count();
                
        long errorCount = metrics.stream()
                .filter(m -> m.getName().equals("error.count"))
                .count();
                
        double errorRate = totalRequests > 0 ? (double) errorCount / totalRequests * 100 : 0;
        
        // Get average response time
        double avgResponseTime = metrics.stream()
                .filter(m -> m.getName().equals("api.response.time"))
                .mapToDouble(MonitoringMetric::getValue)
                .average()
                .orElse(0);
        
        Map<String, Object> health = new HashMap<>();
        health.put("serviceName", serviceName);
        health.put("status", errorRate > errorRateThresholdPercent ? "DEGRADED" : "HEALTHY");
        health.put("errorRate", String.format("%.2f%%", errorRate));
        health.put("avgResponseTime", String.format("%.2f ms", avgResponseTime));
        health.put("metricsCollected", metrics.size());
        
        return health;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDatabaseHealth() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneHourAgo = now.minus(1, ChronoUnit.HOURS);
        
        List<MonitoringMetric> metrics = getMetricsByType("DATABASE", oneHourAgo, now);
        
        Map<String, Object> health = new HashMap<>();
        health.put("status", "HEALTHY");
        
        // Check for slow queries
        long slowQueries = metrics.stream()
                .filter(m -> m.getName().equals("db.query.time") && m.getValue() > 1000)
                .count();
        
        if (slowQueries > 0) {
            health.put("status", "DEGRADED");
            health.put("slowQueries", slowQueries);
        }
        
        // Check connection pool utilization
        Optional<Double> maxPoolUtilization = metrics.stream()
                .filter(m -> m.getName().equals("db.connection.pool.utilization"))
                .map(MonitoringMetric::getValue)
                .max(Double::compare);
                
        maxPoolUtilization.ifPresent(utilization -> {
            health.put("maxConnectionPoolUtilization", String.format("%.1f%%", utilization));
            if (utilization > dbConnectionPoolUtilizationThreshold) {
                health.put("status", "DEGRADED");
            }
        });
        
        return health;
    }

    @Override
    @Scheduled(fixedRate = 60000) // Run every minute
    @Transactional
    public void checkAndTriggerAlerts() {
        log.debug("Running scheduled alert checks");
        
        // Check error rates
        requestCounts.forEach((key, requestCount) -> {
            String[] parts = key.split(":", 2);
            if (parts.length != 2) return;
            
            String serviceName = parts[0];
            String endpoint = parts[1];
            
            int errors = errorCounts.getOrDefault(key, new AtomicInteger(0)).get();
            int requests = requestCount.get();
            
            if (requests > 0) {
                double errorRate = (double) errors / requests * 100;
                
                if (errorRate > errorRateThresholdPercent) {
                    String message = String.format(
                        "High error rate for %s: %.1f%% (%d errors in %d requests)",
                        endpoint, errorRate, errors, requests);
                    
                    alertService.sendAlert(
                        "High Error Rate Detected",
                        message,
                        AlertService.AlertLevel.ERROR
                    );
                }
            }
        });
        
        // Reset counters after checking
        requestCounts.clear();
        errorCounts.clear();
    }

    private void saveMetric(String name, String type, double value, String unit, 
                           String serviceName, Map<String, Object> metadata) {
        try {
            MonitoringMetric metric = MonitoringMetric.builder()
                .name(name)
                .type(type)
                .value(value)
                .unit(unit)
                .recordedAt(LocalDateTime.now())
                .serviceName(serviceName)
                .metadata(metadata != null ? objectMapper.writeValueAsString(metadata) : null)
                .build();
                
            metricRepository.save(metric);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize metric metadata", e);
        }
    }
    
    private void checkAndAlertResourceUsage(String resourceName, double usage, 
                                           double warningThreshold, double criticalThreshold, 
                                           String serviceName) {
        if (usage >= criticalThreshold) {
            String message = String.format(
                "Critical %s usage in %s: %.1f%% (threshold: %.1f%%)", 
                resourceName, serviceName, usage, criticalThreshold);
            alertService.sendAlert("Critical Resource Usage", message, 
                    AlertService.AlertLevel.CRITICAL);
        } else if (usage >= warningThreshold) {
            String message = String.format(
                "High %s usage in %s: %.1f%% (threshold: %.1f%%)", 
                resourceName, serviceName, usage, warningThreshold);
            alertService.sendAlert("High Resource Usage", message, 
                    AlertService.AlertLevel.WARNING);
        }
    }
}
