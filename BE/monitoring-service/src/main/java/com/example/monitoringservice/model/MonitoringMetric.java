package com.example.monitoringservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "monitoring_metrics")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitoringMetric {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String type; // API, DB, SYSTEM, etc.
    
    @Column(nullable = false)
    private double value;
    
    @Column(nullable = false)
    private String unit; // ms, %, count, etc.
    
    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;
    
    @Column(name = "service_name")
    private String serviceName; // Which service this metric belongs to
    
    @Column(columnDefinition = "TEXT")
    private String metadata; // Additional data in JSON format
}
