package com.example.analyticsservice.service;

import com.example.analyticsservice.model.ProjectAnalytics;
import com.example.analyticsservice.model.UserAnalytics;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AnalyticsService {
    
    // User Analytics
    UserAnalytics generateUserAnalytics(Long userId, LocalDate date, String period);
    
    UserAnalytics getUserAnalytics(Long userId, LocalDate date, String period);
    
    List<UserAnalytics> getUserAnalyticsHistory(Long userId, LocalDate startDate, LocalDate endDate, String period);
    
    // Project Analytics
    ProjectAnalytics generateProjectAnalytics(Long projectId, LocalDate startDate, LocalDate endDate, String period);
    
    ProjectAnalytics getProjectAnalytics(Long projectId, LocalDate date, String period);
    
    List<ProjectAnalytics> getProjectAnalyticsHistory(Long projectId, LocalDate startDate, LocalDate endDate, String period);
    
    // Team Analytics
    List<UserAnalytics> getTeamAnalytics(Long teamId, LocalDate startDate, LocalDate endDate, String period);
    
    // System-wide Analytics
    Map<String, Object> getSystemAnalytics(LocalDate startDate, LocalDate endDate, String period);
    
    // Data Collection and Processing
    void collectAndProcessData();
    
    // Data Retention and Cleanup
    /**
     * Cleans up analytics data older than the specified number of days
     * @param retentionDays Number of days of data to retain
     */
    void cleanupOldAnalytics(int retentionDays);
}
