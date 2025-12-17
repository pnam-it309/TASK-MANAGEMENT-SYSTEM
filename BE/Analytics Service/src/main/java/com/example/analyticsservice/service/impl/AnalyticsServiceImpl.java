package com.example.analyticsservice.service.impl;

import com.example.analyticsservice.client.TaskServiceClient;
import com.example.analyticsservice.client.UserServiceClient;
import com.example.analyticsservice.dto.task.TaskDto;
import com.example.analyticsservice.dto.user.UserDto;
import com.example.analyticsservice.model.ProjectAnalytics;
import com.example.analyticsservice.model.UserAnalytics;
import com.example.analyticsservice.repository.ProjectAnalyticsRepository;
import com.example.analyticsservice.repository.UserAnalyticsRepository;
import com.example.analyticsservice.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final UserAnalyticsRepository userAnalyticsRepository;
    private final ProjectAnalyticsRepository projectAnalyticsRepository;
    private final TaskServiceClient taskServiceClient;
    private final UserServiceClient userServiceClient;

    @Override
    public UserAnalytics generateUserAnalytics(Long userId, LocalDate date, String period) {
        log.info("Generating {} analytics for user {} on date {}", period, userId, date);
        
        // Get user data
        UserDto user = userServiceClient.getUserById(userId);
        if (user == null) {
            throw new RuntimeException("User not found with id: " + userId);
        }

        // Get tasks for the user in the specified period
        LocalDate startDate = getStartDateForPeriod(date, period);
        List<TaskDto> tasks = taskServiceClient.getTasksByAssigneeAndDateRange(userId, startDate, date);
        
        // Calculate metrics
        UserAnalytics.Metrics metrics = calculateUserMetrics(tasks, startDate, date);
        
        // Create or update analytics
        UserAnalytics analytics = userAnalyticsRepository
                .findByUserIdAndDateAndPeriod(userId, date, period)
                .orElse(new UserAnalytics());
        
        analytics.setUserId(userId);
        analytics.setDate(date);
        analytics.setPeriod(period);
        analytics.setMetrics(metrics);
        
        return userAnalyticsRepository.save(analytics);
    }

    @Override
    public UserAnalytics getUserAnalytics(Long userId, LocalDate date, String period) {
        return userAnalyticsRepository
                .findByUserIdAndDateAndPeriod(userId, date, period)
                .orElseGet(() -> generateUserAnalytics(userId, date, period));
    }

    @Override
    public List<UserAnalytics> getUserAnalyticsHistory(Long userId, LocalDate startDate, LocalDate endDate, String period) {
        List<UserAnalytics> existingAnalytics = userAnalyticsRepository
                .findByUserIdAndDateBetween(userId, startDate, endDate);
        
        // If no analytics found for the period, generate them
        if (existingAnalytics.isEmpty()) {
            return generateUserAnalyticsForPeriod(userId, startDate, endDate, period);
        }
        
        return existingAnalytics;
    }

    @Override
    public ProjectAnalytics generateProjectAnalytics(Long projectId, LocalDate startDate, LocalDate endDate, String period) {
        log.info("Generating {} analytics for project {} from {} to {}", period, projectId, startDate, endDate);
        
        // Get project tasks
        List<TaskDto> tasks = taskServiceClient.getTasksByProjectAndDateRange(projectId, startDate, endDate);
        
        // Calculate metrics
        ProjectAnalytics.Metrics metrics = calculateProjectMetrics(tasks, startDate, endDate);
        
        // Calculate trends if enough data is available
        ProjectAnalytics.Trends trends = calculateProjectTrends(projectId, startDate, endDate, period);
        
        // Create or update analytics
        ProjectAnalytics analytics = projectAnalyticsRepository
                .findByProjectIdAndPeriodAndStartDate(projectId, period, startDate)
                .orElse(new ProjectAnalytics());
        
        analytics.setProjectId(projectId);
        analytics.setPeriod(period);
        analytics.setStartDate(startDate);
        analytics.setEndDate(endDate);
        analytics.setMetrics(metrics);
        analytics.setTrends(trends);
        
        return projectAnalyticsRepository.save(analytics);
    }

    @Override
    public ProjectAnalytics getProjectAnalytics(Long projectId, LocalDate date, String period) {
        LocalDate startDate = getStartDateForPeriod(date, period);
        return projectAnalyticsRepository
                .findByProjectIdAndPeriodAndStartDate(projectId, period, startDate)
                .orElseGet(() -> generateProjectAnalytics(projectId, startDate, date, period));
    }

    @Override
    public List<ProjectAnalytics> getProjectAnalyticsHistory(Long projectId, LocalDate startDate, LocalDate endDate, String period) {
        List<ProjectAnalytics> existingAnalytics = projectAnalyticsRepository
                .findByProjectIdAndStartDateBetween(projectId, startDate, endDate);
        
        // If no analytics found for the period, generate them
        if (existingAnalytics.isEmpty()) {
            return generateProjectAnalyticsForPeriod(projectId, startDate, endDate, period);
        }
        
        return existingAnalytics;
    }

    @Override
    public List<UserAnalytics> getTeamAnalytics(Long teamId, LocalDate startDate, LocalDate endDate, String period) {
        // Get team members
        List<UserDto> teamMembers = userServiceClient.getUsersByTeam(teamId);
        
        return teamMembers.stream()
                .map(user -> {
                    // Get or generate analytics for each team member
                    List<UserAnalytics> userAnalytics = userAnalyticsRepository
                            .findByUserIdAndDateBetween(user.getId(), startDate, endDate);
                    
                    if (userAnalytics.isEmpty()) {
                        return generateUserAnalyticsForPeriod(user.getId(), startDate, endDate, period);
                    }
                    return userAnalytics;
                })
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getSystemAnalytics(LocalDate startDate, LocalDate endDate, String period) {
        Map<String, Object> systemAnalytics = new HashMap<>();
        
        // Get all active users
        List<UserDto> activeUsers = userServiceClient.getActiveUsers();
        systemAnalytics.put("totalUsers", activeUsers.size());
        
        // Get system-wide task statistics
        Map<String, Object> taskStats = taskServiceClient.getTaskStats(null, null, startDate, endDate);
        systemAnalytics.putAll(taskStats);
        
        // Get user activity statistics
        Map<String, Object> userActivityStats = userServiceClient.getUserActivityStats(null, startDate.toString(), endDate.toString());
        systemAnalytics.putAll(userActivityStats);
        
        return systemAnalytics;
    }

    @Override
    @Scheduled(cron = "0 0 1 * * ?") // Run daily at 1 AM
    public void collectAndProcessData() {
        log.info("Starting scheduled data collection and processing");
        LocalDate today = LocalDate.now();
        
        // Process daily analytics for all active users
        List<UserDto> activeUsers = userServiceClient.getActiveUsers();
        activeUsers.forEach(user -> {
            try {
                generateUserAnalytics(user.getId(), today, "daily");
            } catch (Exception e) {
                log.error("Error generating daily analytics for user {}: {}", user.getId(), e.getMessage(), e);
            }
        });
        
        // Process weekly analytics on Sundays
        if (today.getDayOfWeek() == DayOfWeek.SUNDAY) {
            LocalDate weekStart = today.minusDays(6);
            activeUsers.forEach(user -> {
                try {
                    generateUserAnalytics(user.getId(), today, "weekly");
                } catch (Exception e) {
                    log.error("Error generating weekly analytics for user {}: {}", user.getId(), e.getMessage(), e);
                }
            });
        }
        
        // Process monthly analytics on the first day of the month
        if (today.getDayOfMonth() == 1) {
            LocalDate monthStart = today.minusMonths(1).withDayOfMonth(1);
            activeUsers.forEach(user -> {
                try {
                    generateUserAnalytics(user.getId(), today, "monthly");
                } catch (Exception e) {
                    log.error("Error generating monthly analytics for user {}: {}", user.getId(), e.getMessage(), e);
                }
            });
        }
        
        log.info("Completed scheduled data collection and processing");
    }

    @Override
    public void cleanupOldAnalytics(int retentionDays) {
        log.info("Starting cleanup of analytics data older than {} days", retentionDays);
        LocalDate cutoffDate = LocalDate.now().minusDays(retentionDays);
        
        // Delete old user analytics
        List<UserAnalytics> oldUserAnalytics = userAnalyticsRepository.findByDateBefore(cutoffDate);
        if (!oldUserAnalytics.isEmpty()) {
            userAnalyticsRepository.deleteAll(oldUserAnalytics);
            log.info("Deleted {} old user analytics records", oldUserAnalytics.size());
        }
        
        // Delete old project analytics
        List<ProjectAnalytics> oldProjectAnalytics = projectAnalyticsRepository.findByEndDateBefore(cutoffDate);
        if (!oldProjectAnalytics.isEmpty()) {
            projectAnalyticsRepository.deleteAll(oldProjectAnalytics);
            log.info("Deleted {} old project analytics records", oldProjectAnalytics.size());
        }
        
        log.info("Completed cleanup of old analytics data");
    }

    // Helper methods
    private LocalDate getStartDateForPeriod(LocalDate endDate, String period) {
        return switch (period.toLowerCase()) {
            case "daily" -> endDate;
            case "weekly" -> endDate.minusWeeks(1);
            case "monthly" -> endDate.minusMonths(1);
            default -> throw new IllegalArgumentException("Unsupported period: " + period);
        };
    }

    private UserAnalytics.Metrics calculateUserMetrics(List<TaskDto> tasks, LocalDate startDate, LocalDate endDate) {
        UserAnalytics.Metrics metrics = new UserAnalytics.Metrics();
        
        int totalTasks = tasks.size();
        int completedTasks = (int) tasks.stream()
                .filter(task -> "DONE".equalsIgnoreCase(task.getStatus()))
                .count();
        int overdueTasks = (int) tasks.stream()
                .filter(task -> task.getDueDate() != null && 
                        task.getDueDate().isBefore(LocalDate.now()) && 
                        !"DONE".equalsIgnoreCase(task.getStatus()))
                .count();
        
        double totalWorkHours = tasks.stream()
                .mapToDouble(task -> task.getActualHours() != null ? task.getActualHours() : 0.0)
                .sum();
        
        double avgCompletionTime = tasks.stream()
                .filter(task -> task.getStartDate() != null && task.getEndDate() != null)
                .mapToLong(task -> Duration.between(
                        task.getStartDate().atStartOfDay(), 
                        task.getEndDate().atStartOfDay()
                ).toHours())
                .average()
                .orElse(0.0);
        
        // Calculate productivity score (simplified example)
        double productivityScore = 0.0;
        if (totalTasks > 0) {
            double completionRate = (double) completedTasks / totalTasks;
            double onTimeRate = 1.0 - ((double) overdueTasks / totalTasks);
            productivityScore = (completionRate * 0.6) + (onTimeRate * 0.4);
        }
        
        // Group tasks by type and calculate time spent
        Map<String, Double> timeSpentByTaskType = tasks.stream()
                .collect(Collectors.groupingBy(
                        TaskDto::getTaskType,
                        Collectors.summingDouble(task -> task.getActualHours() != null ? task.getActualHours() : 0.0)
                ));
        
        // Group tasks by priority
        Map<String, Long> tasksByPriority = tasks.stream()
                .collect(Collectors.groupingBy(
                        TaskDto::getPriority,
                        Collectors.counting()
                ));
        
        // Group tasks by status
        Map<String, Long> tasksByStatus = tasks.stream()
                .collect(Collectors.groupingBy(
                        TaskDto::getStatus,
                        Collectors.counting()
                ));
        
        // Set metrics
        metrics.setTasksCreated(totalTasks);
        metrics.setTasksCompleted(completedTasks);
        metrics.setTasksOverdue(overdueTasks);
        metrics.setTotalWorkHours(totalWorkHours);
        metrics.setAvgTaskCompletionTime(avgCompletionTime);
        metrics.setProductivityScore(productivityScore);
        metrics.setTimeSpentByTaskType(timeSpentByTaskType);
        
        // Convert Long to Integer for the maps
        metrics.setTasksByPriority(tasksByPriority.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().intValue())));
        metrics.setTasksByStatus(tasksByStatus.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().intValue())));
        
        return metrics;
    }

    private ProjectAnalytics.Metrics calculateProjectMetrics(List<TaskDto> tasks, LocalDate startDate, LocalDate endDate) {
        ProjectAnalytics.Metrics metrics = new ProjectAnalytics.Metrics();
        
        int totalTasks = tasks.size();
        int completedTasks = (int) tasks.stream()
                .filter(task -> "DONE".equalsIgnoreCase(task.getStatus()))
                .count();
        
        double completionRate = totalTasks > 0 ? (double) completedTasks / totalTasks : 0.0;
        
        double avgCompletionTime = tasks.stream()
                .filter(task -> task.getStartDate() != null && task.getEndDate() != null)
                .mapToLong(task -> Duration.between(
                        task.getStartDate().atStartOfDay(), 
                        task.getEndDate().atStartOfDay()
                ).toHours())
                .average()
                .orElse(0.0);
        
        // Calculate team velocity (tasks completed per day)
        long daysBetween = Duration.between(startDate.atStartOfDay(), endDate.atStartOfDay()).toDays() + 1;
        double teamVelocity = daysBetween > 0 ? (double) completedTasks / daysBetween : 0.0;
        
        // Group tasks by status
        Map<String, Integer> tasksByStatus = tasks.stream()
                .collect(Collectors.groupingBy(
                        TaskDto::getStatus,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));
        
        // Group tasks by priority
        Map<String, Integer> tasksByPriority = tasks.stream()
                .collect(Collectors.groupingBy(
                        TaskDto::getPriority,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));
        
        // Set metrics
        metrics.setTotalTasks(totalTasks);
        metrics.setCompletedTasks(completedTasks);
        metrics.setCompletionRate(completionRate);
        metrics.setAvgCompletionTime(avgCompletionTime);
        metrics.setTeamVelocity(teamVelocity);
        metrics.setTasksByStatus(tasksByStatus);
        metrics.setTasksByPriority(tasksByPriority);
        
        return metrics;
    }

    private ProjectAnalytics.Trends calculateProjectTrends(Long projectId, LocalDate startDate, LocalDate endDate, String period) {
        ProjectAnalytics.Trends trends = new ProjectAnalytics.Trends();
        
        // Get historical data for the project
        List<ProjectAnalytics> historicalData = projectAnalyticsRepository
                .findByProjectIdAndStartDateBetween(projectId, startDate.minusMonths(3), endDate);
        
        // Calculate completion rate trend
        Map<String, Double> completionRateTrend = historicalData.stream()
                .collect(Collectors.toMap(
                        data -> data.getStartDate().toString(),
                        data -> data.getMetrics().getCompletionRate()
                ));
        
        // Calculate task completion trend
        Map<String, Integer> taskCompletionTrend = historicalData.stream()
                .collect(Collectors.toMap(
                        data -> data.getStartDate().toString(),
                        data -> data.getMetrics().getCompletedTasks()
                ));
        
        // Calculate task creation trend (simplified)
        Map<String, Integer> taskCreationTrend = historicalData.stream()
                .collect(Collectors.toMap(
                        data -> data.getStartDate().toString(),
                        data -> data.getMetrics().getTotalTasks()
                ));
        
        // Calculate estimated vs actual hours (simplified)
        Map<String, Double> estimatedVsActualHours = new HashMap<>();
        historicalData.forEach(data -> {
            // This is a simplified example - in a real app, you'd need to fetch task details
            double estimated = 0.0;
            double actual = 0.0;
            
            // Add to trend map
            estimatedVsActualHours.put(data.getStartDate().toString() + "_estimated", estimated);
            estimatedVsActualHours.put(data.getStartDate().toString() + "_actual", actual);
        });
        
        // Set trends
        trends.setCompletionRateTrend(completionRateTrend);
        trends.setTaskCompletionTrend(taskCompletionTrend);
        trends.setTaskCreationTrend(taskCreationTrend);
        trends.setEstimatedVsActualHours(estimatedVsActualHours);
        
        return trends;
    }

    private List<UserAnalytics> generateUserAnalyticsForPeriod(Long userId, LocalDate startDate, LocalDate endDate, String period) {
        List<UserAnalytics> analytics = new ArrayList<>();
        LocalDate currentDate = startDate;
        
        while (!currentDate.isAfter(endDate)) {
            try {
                UserAnalytics analyticsForDate = generateUserAnalytics(userId, currentDate, period);
                analytics.add(analyticsForDate);
            } catch (Exception e) {
                log.error("Error generating analytics for user {} on date {}: {}", 
                        userId, currentDate, e.getMessage(), e);
            }
            
            // Move to the next period
            currentDate = getNextPeriodDate(currentDate, period);
        }
        
        return analytics;
    }

    private List<ProjectAnalytics> generateProjectAnalyticsForPeriod(Long projectId, LocalDate startDate, LocalDate endDate, String period) {
        List<ProjectAnalytics> analytics = new ArrayList<>();
        LocalDate currentStartDate = startDate;
        
        while (!currentStartDate.isAfter(endDate)) {
            LocalDate currentEndDate = getEndOfPeriod(currentStartDate, period);
            if (currentEndDate.isAfter(endDate)) {
                currentEndDate = endDate;
            }
            
            try {
                ProjectAnalytics analyticsForPeriod = generateProjectAnalytics(
                        projectId, currentStartDate, currentEndDate, period);
                analytics.add(analyticsForPeriod);
            } catch (Exception e) {
                log.error("Error generating analytics for project {} from {} to {}: {}", 
                        projectId, currentStartDate, currentEndDate, e.getMessage(), e);
            }
            
            // Move to the next period
            currentStartDate = currentEndDate.plusDays(1);
        }
        
        return analytics;
    }

    private LocalDate getNextPeriodDate(LocalDate currentDate, String period) {
        return switch (period.toLowerCase()) {
            case "daily" -> currentDate.plusDays(1);
            case "weekly" -> currentDate.plusWeeks(1);
            case "monthly" -> currentDate.plusMonths(1);
            default -> throw new IllegalArgumentException("Unsupported period: " + period);
        };
    }

    private LocalDate getEndOfPeriod(LocalDate startDate, String period) {
        return switch (period.toLowerCase()) {
            case "daily" -> startDate;
            case "weekly" -> startDate.plusDays(6);
            case "monthly" -> startDate.withDayOfMonth(startDate.lengthOfMonth());
            default -> throw new IllegalArgumentException("Unsupported period: " + period);
        };
    }
}
