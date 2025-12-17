package com.example.analyticsservice.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;
import java.util.Map;

@Data
@Document(collection = "project_analytics")
public class ProjectAnalytics {
    @Id
    private String id;
    private Long projectId;
    private String period; // daily, weekly, monthly
    private LocalDate startDate;
    private LocalDate endDate;
    private Metrics metrics;
    private Trends trends;
    
    @Data
    public static class Metrics {
        private int totalTasks;
        private int completedTasks;
        private double completionRate;
        private double avgCompletionTime; // in hours
        private double teamVelocity;
        private double budgetUtilization;
        private Map<String, Integer> tasksByStatus;
        private Map<String, Integer> tasksByPriority;
    }
    
    @Data
    public static class Trends {
        private Map<String, Double> completionRateTrend;
        private Map<String, Integer> taskCompletionTrend;
        private Map<String, Integer> taskCreationTrend;
        private Map<String, Double> estimatedVsActualHours;
    }
}
