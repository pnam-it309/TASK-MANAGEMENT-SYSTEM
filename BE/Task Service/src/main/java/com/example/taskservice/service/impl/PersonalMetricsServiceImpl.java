package com.example.taskservice.service.impl;

import com.example.taskservice.model.dto.PersonalMetricsResponse;
import com.example.taskservice.model.entity.TaskEntity;
import com.example.taskservice.model.entity.UserEntity;
import com.example.taskservice.repository.TaskRepository;
import com.example.taskservice.repository.UserRepository;
import com.example.taskservice.service.PersonalMetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PersonalMetricsServiceImpl implements PersonalMetricsService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @Override
    public PersonalMetricsResponse getPersonalMetrics(Long userId, LocalDate startDate, LocalDate endDate) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<TaskEntity> userTasks = taskRepository.findByAssigneeIdAndCreatedAtBetween(
                userId, 
                com.example.taskservice.util.DateUtil.toOffsetDateTime(startDate), 
                com.example.taskservice.util.DateUtil.toOffsetDateTime(endDate.plusDays(1))
        );

        return buildMetricsResponse(user, userTasks, startDate, endDate);
    }

    @Override
    public PersonalMetricsResponse getPersonalMetrics(Long userId, String period) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = switch (period.toLowerCase()) {
            case "week" -> endDate.minusWeeks(1);
            case "month" -> endDate.withDayOfMonth(1);
            case "year" -> endDate.withDayOfYear(1);
            default -> throw new IllegalArgumentException("Invalid period. Use 'week', 'month', or 'year'.");
        };
        
        return getPersonalMetrics(userId, startDate, endDate);
    }

    private PersonalMetricsResponse buildMetricsResponse(UserEntity user, List<TaskEntity> tasks, 
                                                       LocalDate startDate, LocalDate endDate) {
        long totalTasks = tasks.size();
        long completedTasks = tasks.stream()
                .filter(t -> "DONE".equals(t.getStatus()))
                .count();
        long overdueTasks = tasks.stream()
                .filter(t -> t.getDueDate() != null && 
                           t.getDueDate().isBefore(LocalDate.now()) && 
                           !"DONE".equals(t.getStatus()))
                .count();
        long inProgressTasks = tasks.stream()
                .filter(t -> "IN_PROGRESS".equals(t.getStatus()) || "REVIEW".equals(t.getStatus()))
                .count();

        // Calculate average completion time (in hours)
        double avgCompletionTime = tasks.stream()
                .filter(t -> t.getStartDate() != null && t.getEndDate() != null)
                .mapToLong(t -> ChronoUnit.HOURS.between(t.getStartDate(), t.getEndDate()))
                .average()
                .orElse(0.0);

        // Calculate productivity score (simplified example)
        double productivityScore = calculateProductivityScore(tasks);

        // Group tasks by status, priority, and type
        Map<String, Long> tasksByStatus = tasks.stream()
                .collect(Collectors.groupingBy(t -> t.getStatus().name(), Collectors.counting()));
        
        Map<String, Long> tasksByPriority = tasks.stream()
                .collect(Collectors.groupingBy(t -> t.getPriority().name(), Collectors.counting()));
        
        Map<String, Long> tasksByType = tasks.stream()
                .collect(Collectors.groupingBy(t -> t.getTaskType().name(), Collectors.counting()));

        // Generate weekly trends
        List<PersonalMetricsResponse.WeeklyTrend> weeklyTrends = generateWeeklyTrends(tasks, startDate, endDate);
        
        // Generate monthly trends
        List<PersonalMetricsResponse.MonthlyTrend> monthlyTrends = generateMonthlyTrends(tasks, startDate, endDate);

        // Generate improvement suggestions
        List<String> suggestions = generateImprovementSuggestions(
                (int) totalTasks, (int) completedTasks, (int) overdueTasks, productivityScore);

        return PersonalMetricsResponse.builder()
                .userId(user.getId())
                .fullName(user.getFullName())
                .startDate(startDate)
                .endDate(endDate)
                .totalTasksAssigned((int) totalTasks)
                .tasksCompleted((int) completedTasks)
                .tasksOverdue((int) overdueTasks)
                .tasksInProgress((int) inProgressTasks)
                .averageCompletionTimeHours(avgCompletionTime)
                .productivityScore(productivityScore)
                .tasksByStatus(tasksByStatus)
                .tasksByPriority(tasksByPriority)
                .tasksByType(tasksByType)
                .weeklyTrends(weeklyTrends)
                .monthlyTrends(monthlyTrends)
                .improvementSuggestions(suggestions)
                .build();
    }

    private double calculateProductivityScore(List<TaskEntity> tasks) {
        if (tasks.isEmpty()) return 0;
        
        double completedWeight = 0.5;
        double onTimeWeight = 0.3;
        double complexityWeight = 0.2;
        
        long totalTasks = tasks.size();
        long completedTasks = tasks.stream().filter(t -> "DONE".equals(t.getStatus())).count();
        long onTimeTasks = tasks.stream()
                .filter(t -> "DONE".equals(t.getStatus()) && 
                           (t.getDueDate() == null || !t.getEndDate().isAfter(t.getDueDate())))
                .count();
        
        // Simple complexity calculation based on priority
        long complexityScore = tasks.stream()
                .mapToInt(t -> switch (t.getPriority()) {
                    case URGENT -> 3;
                    case HIGH -> 2;
                    case MEDIUM -> 1;
                    case LOW -> 0;
                })
                .sum();
        
        double completionRate = (double) completedTasks / totalTasks;
        double onTimeRate = completedTasks > 0 ? (double) onTimeTasks / completedTasks : 0;
        double avgComplexity = (double) complexityScore / totalTasks;
        
        return (completionRate * completedWeight) + 
               (onTimeRate * onTimeWeight) + 
               (avgComplexity * complexityWeight);
    }

    private List<PersonalMetricsResponse.WeeklyTrend> generateWeeklyTrends(
            List<TaskEntity> tasks, LocalDate startDate, LocalDate endDate) {
        Map<String, List<TaskEntity>> tasksByWeek = tasks.stream()
                .collect(Collectors.groupingBy(
                        task -> "Week " + (task.getCreatedAt().getDayOfYear() / 7 + 1)
                ));

        return tasksByWeek.entrySet().stream()
                .map(entry -> {
                    String week = entry.getKey();
                    List<TaskEntity> weekTasks = entry.getValue();
                    long completed = weekTasks.stream().filter(t -> "DONE".equals(t.getStatus())).count();
                    double productivity = calculateProductivityScore(weekTasks);
                    
                    return PersonalMetricsResponse.WeeklyTrend.builder()
                            .week(week)
                            .tasksCompleted((int) completed)
                            .tasksCreated(weekTasks.size())
                            .productivityScore(productivity)
                            .build();
                })
                .sorted(Comparator.comparing(PersonalMetricsResponse.WeeklyTrend::getWeek))
                .collect(Collectors.toList());
    }

    private List<PersonalMetricsResponse.MonthlyTrend> generateMonthlyTrends(
            List<TaskEntity> tasks, LocalDate startDate, LocalDate endDate) {
        Map<String, List<TaskEntity>> tasksByMonth = tasks.stream()
                .collect(Collectors.groupingBy(
                        task -> YearMonth.from(task.getCreatedAt()).toString()
                ));

        return tasksByMonth.entrySet().stream()
                .map(entry -> {
                    String month = entry.getKey();
                    List<TaskEntity> monthTasks = entry.getValue();
                    long completed = monthTasks.stream()
                            .filter(t -> "DONE".equals(t.getStatus()))
                            .count();
                    double avgTime = monthTasks.stream()
                            .filter(t -> t.getStartDate() != null && t.getEndDate() != null)
                            .mapToLong(t -> ChronoUnit.HOURS.between(t.getStartDate(), t.getEndDate()))
                            .average()
                            .orElse(0.0);
                    double productivity = calculateProductivityScore(monthTasks);
                    
                    return PersonalMetricsResponse.MonthlyTrend.builder()
                            .month(month)
                            .tasksCompleted((int) completed)
                            .averageCompletionTimeHours(avgTime)
                            .productivityScore(productivity)
                            .build();
                })
                .sorted(Comparator.comparing(PersonalMetricsResponse.MonthlyTrend::getMonth))
                .collect(Collectors.toList());
    }

    private List<String> generateImprovementSuggestions(int totalTasks, int completedTasks, 
                                                       int overdueTasks, double productivityScore) {
        List<String> suggestions = new ArrayList<>();
        
        if (totalTasks == 0) {
            suggestions.add("You don't have any tasks assigned yet. Consider taking on more responsibilities!");
            return suggestions;
        }
        
        double completionRate = (double) completedTasks / totalTasks;
        double overdueRate = (double) overdueTasks / totalTasks;
        
        if (completionRate < 0.5) {
            suggestions.add("Your task completion rate is low. Consider focusing on completing existing tasks before taking on new ones.");
        }
        
        if (overdueRate > 0.3) {
            suggestions.add(String.format("You have %d overdue tasks. Try to prioritize tasks with closer deadlines.", overdueTasks));
        }
        
        if (productivityScore < 0.5) {
            suggestions.add("Your productivity score could be improved. Consider focusing on high-priority tasks first.");
        }
        
        if (suggestions.isEmpty()) {
            suggestions.add("Great job! You're doing well with your tasks. Keep up the good work!");
        }
        
        return suggestions;
    }
}
