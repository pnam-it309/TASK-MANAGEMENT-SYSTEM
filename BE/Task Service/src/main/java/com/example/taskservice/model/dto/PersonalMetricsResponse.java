package com.example.taskservice.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalMetricsResponse {
    private Long userId;
    private String fullName;
    private LocalDate startDate;
    private LocalDate endDate;
    
    // Basic metrics
    private int totalTasksAssigned;
    private int tasksCompleted;
    private int tasksOverdue;
    private int tasksInProgress;
    private double averageCompletionTimeHours;
    private double productivityScore;
    
    // Time metrics
    private double totalWorkHours;
    private double averageDailyWorkHours;
    private Map<String, Double> weeklyWorkload; // Week number to hours
    
    // Task distribution
    private Map<String, Long> tasksByStatus;
    private Map<String, Long> tasksByPriority;
    private Map<String, Long> tasksByType;
    
    // Performance trends
    private List<WeeklyTrend> weeklyTrends;
    private List<MonthlyTrend> monthlyTrends;
    
    // Improvement suggestions
    private List<String> improvementSuggestions;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WeeklyTrend {
        private String week;
        private int tasksCompleted;
        private int tasksCreated;
        private double productivityScore;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyTrend {
        private String month;
        private int tasksCompleted;
        private double averageCompletionTimeHours;
        private double productivityScore;
    }
}
