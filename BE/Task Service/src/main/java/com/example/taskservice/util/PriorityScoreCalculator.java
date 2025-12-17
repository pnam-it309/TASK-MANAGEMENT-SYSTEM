package com.example.taskservice.util;

import com.example.taskservice.model.entity.Priority;
import com.example.taskservice.model.entity.TaskType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class PriorityScoreCalculator {
    public static BigDecimal calculate(Priority priority,
                                       TaskType taskType,
                                       List<String> tags,
                                       LocalDate dueDate,
                                       BigDecimal estimatedHours) {
        // priority_weight: map enum to 0-100 scale
        int priorityWeight = switch (priority == null ? Priority.MEDIUM : priority) {
            case LOW -> 25; case MEDIUM -> 50; case HIGH -> 75; case URGENT -> 100;
        };

        // urgency_weight based on due date proximity
        int urgencyWeight = 0;
        if (dueDate != null) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
            if (days <= 0) urgencyWeight = 100;            // due today or overdue
            else if (days <= 3) urgencyWeight = 80;
            else if (days <= 7) urgencyWeight = 60;
            else if (days <= 14) urgencyWeight = 40;
            else if (days <= 30) urgencyWeight = 20;
            else urgencyWeight = 0;
        }

        double score = priorityWeight * 0.6 + urgencyWeight * 0.4;
        score = Math.max(0, Math.min(score, 100));
        return BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP);
    }
}
