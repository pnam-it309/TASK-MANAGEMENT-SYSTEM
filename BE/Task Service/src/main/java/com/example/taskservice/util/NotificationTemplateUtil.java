package com.example.taskservice.util;

import com.example.taskservice.model.entity.TaskEntity;
import com.example.taskservice.model.entity.Status;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class NotificationTemplateUtil {
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
    private static final DateTimeFormatter DATE_ONLY_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    
    public String getTaskAssignedTemplate(TaskEntity task, String assigneeName) {
        return String.format(
            """
            🎯 New Task Assigned
            
            You have been assigned a new task:
            
            📌 %s
            📅 Due: %s
            🏷️ Priority: %s
            
            Description:
            %s
            
            View task: %s
            """,
            task.getTitle(),
            formatDate(task.getDueDate()),
            task.getPriority(),
            task.getDescription(),
            generateTaskUrl(task.getId())
        );
    }
    
    public String getDeadlineSoonTemplate(TaskEntity task, long daysUntilDeadline) {
        return String.format(
            """
            ⏳ Deadline Approaching
            
            Task "%s" is due in %d %s!
            
            📅 Due: %s
            📌 Priority: %s
            
            Complete it soon to stay on track!
            """,
            task.getTitle(),
            daysUntilDeadline,
            daysUntilDeadline == 1 ? "day" : "days",
            formatDate(task.getDueDate()),
            task.getPriority()
        );
    }
    
    public String getTaskOverdueTemplate(TaskEntity task, long daysOverdue) {
        return String.format(
            """
            ⚠️ Task Overdue by %d %s
            
            The deadline for "%s" has passed!
            
            📅 Was due: %s
            📌 Priority: %s
            
            Please complete this task as soon as possible.
            """,
            daysOverdue,
            daysOverdue == 1 ? "day" : "days",
            task.getTitle(),
            formatDate(task.getDueDate()),
            task.getPriority()
        );
    }
    
    public String getStatusChangeTemplate(TaskEntity task, Status oldStatus, Status newStatus, String changerName) {
        return String.format(
            """
            🔄 Status Updated
            
            The status of "%s" has been changed from %s to %s by %s.
            
            📝 Current Status: %s
            📅 Due: %s
            
            View task: %s
            """,
            task.getTitle(),
            formatStatus(oldStatus),
            formatStatus(newStatus),
            changerName,
            formatStatus(newStatus),
            formatDate(task.getDueDate()),
            generateTaskUrl(task.getId())
        );
    }

    public String getImportantTaskTemplate(TaskEntity task) {
        return String.format(
            """
            ⭐ Important Task Update
            
            Task "%s" has been marked as important!
            
            📌 Priority Score: %.2f
            📅 Due: %s
            
            Check it out: %s
            """,
            task.getTitle(),
            task.getCalculatedPriorityScore(),
            formatDate(task.getDueDate()),
            generateTaskUrl(task.getId())
        );
    }
    
    private String formatDate(LocalDateTime date) {
        return date != null ? date.format(DATE_FORMAT) : "Not set";
    }

    private String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_ONLY_FORMAT) : "Not set";
    }
    
    private String formatStatus(Status status) {
        if (status == null) return "N/A";
        return status.toString().charAt(0) + status.toString().substring(1).toLowerCase().replace("_", " ");
    }
    
    private String generateTaskUrl(Long taskId) {
        return String.format("https://your-app.com/tasks/%d", taskId);
    }
    
    public long calculateDaysUntilDeadline(LocalDateTime dueDate) {
        if (dueDate == null) return Long.MAX_VALUE;
        return Duration.between(LocalDateTime.now(), dueDate).toDays();
    }

    public long calculateDaysUntilDeadline(LocalDate dueDate) {
        if (dueDate == null) return Long.MAX_VALUE;
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }
    
    public long calculateDaysOverdue(LocalDateTime dueDate) {
        if (dueDate == null) return 0;
        return Math.max(0, Duration.between(dueDate, LocalDateTime.now()).toDays());
    }

    public long calculateDaysOverdue(LocalDate dueDate) {
        if (dueDate == null) return 0;
        return Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(dueDate, LocalDate.now()));
    }
}
