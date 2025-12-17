package com.example.analyticsservice.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;
import java.util.Map;

@Data
@Document(collection = "user_analytics")
public class UserAnalytics {
    @Id
    private String id;
    private Long userId;
    private LocalDate date;
    private String period; // daily, weekly, monthly
    private Metrics metrics;
    
    @Data
    public static class Metrics {
        private int tasksCreated;
        private int tasksCompleted;
        private int tasksOverdue;
        private double totalWorkHours;
        private double avgTaskCompletionTime; // in hours
        private double productivityScore;
        private Map<String, Double> timeSpentByTaskType;
        private Map<String, Integer> tasksByPriority;
        private Map<String, Integer> tasksByStatus;
    }
}
