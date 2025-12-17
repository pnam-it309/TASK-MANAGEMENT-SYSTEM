package com.example.taskservice.scheduler;

import com.example.taskservice.client.NotificationClient;
import com.example.taskservice.model.entity.Status;
import com.example.taskservice.model.entity.TaskEntity;
import com.example.taskservice.repository.TaskRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
public class DeadlineAlertScheduler {
    private final TaskRepository taskRepository;
    private final NotificationClient notificationClient;

    public DeadlineAlertScheduler(TaskRepository taskRepository, NotificationClient notificationClient) {
        this.taskRepository = taskRepository;
        this.notificationClient = notificationClient;
    }

    // Run every day at 09:00 server time
    @Scheduled(cron = "0 0 9 * * *")
    public void checkDeadlinesDaily() {
        List<Status> terminal = Arrays.asList(Status.DONE, Status.CANCELLED);

        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        // Due soon: today to tomorrow inclusive
        List<TaskEntity> dueSoon = taskRepository.findByDueDateBetweenAndStatusNotIn(today, tomorrow, terminal);
        for (TaskEntity t : dueSoon) {
            notifyBoth(t, true);
        }

        // Overdue: before today
        List<TaskEntity> overdue = taskRepository.findByDueDateBeforeAndStatusNotIn(today, terminal);
        for (TaskEntity t : overdue) {
            notifyBoth(t, false);
        }
    }

    private void notifyBoth(TaskEntity task, boolean isDueSoon) {
        Long assigneeId = task.getAssigneeId();
        Long reporterId = task.getReporterId();
        if (isDueSoon) {
            notificationClient.notifyDeadlineSoon(task, assigneeId);
            if (reporterId != null && !reporterId.equals(assigneeId)) {
                notificationClient.notifyDeadlineSoon(task, reporterId);
            }
        } else {
            notificationClient.notifyOverdue(task, assigneeId);
            if (reporterId != null && !reporterId.equals(assigneeId)) {
                notificationClient.notifyOverdue(task, reporterId);
            }
        }
    }
}
