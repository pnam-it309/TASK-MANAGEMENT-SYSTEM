package com.example.monitoringservice.controller;

import com.example.monitoringservice.model.MonitoringMetric;
import com.example.monitoringservice.service.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/monitoring")
@RequiredArgsConstructor
public class MonitoringController {

    private final MonitoringService monitoringService;

    @GetMapping("/metrics")
    public ResponseEntity<List<MonitoringMetric>> getMetrics(
            @RequestParam String name,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(monitoringService.getMetrics(name, start, end));
    }

    @GetMapping("/metrics/type/{type}")
    public ResponseEntity<List<MonitoringMetric>> getMetricsByType(
            @PathVariable String type,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(monitoringService.getMetricsByType(type, start, end));
    }

    @GetMapping("/metrics/service/{serviceName}")
    public ResponseEntity<List<MonitoringMetric>> getServiceMetrics(
            @PathVariable String serviceName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(monitoringService.getServiceMetrics(serviceName, start, end));
    }

    @GetMapping("/health/service/{serviceName}")
    public ResponseEntity<Map<String, Object>> getServiceHealth(@PathVariable String serviceName) {
        return ResponseEntity.ok(monitoringService.getServiceHealth(serviceName));
    }

    @GetMapping("/health/database")
    public ResponseEntity<Map<String, Object>> getDatabaseHealth() {
        return ResponseEntity.ok(monitoringService.getDatabaseHealth());
    }
}