package com.example.taskservice.client;

import com.example.taskservice.model.entity.TaskEntity;
import com.example.taskservice.model.entity.Status;
import com.example.taskservice.model.entity.UserEntity;
import com.example.taskservice.repository.UserRepository;
import com.example.taskservice.util.NotificationTemplateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationClient {
    
    private final RestTemplate restTemplate;
    private final UserRepository userRepository;
    private final NotificationTemplateUtil templateUtil;
    
    @Value("${notification.service.url:http://notification-service/api/notifications}")
    private String notificationServiceUrl;
    
    public void notifyTaskAssigned(TaskEntity task, Long assigneeId) {
        try {
            Optional<UserEntity> assignee = userRepository.findById(assigneeId);
            if (assignee.isEmpty()) {
                log.warn("Assignee with id {} not found for task {}", assigneeId, task.getId());
                return;
            }
            
            String message = templateUtil.getTaskAssignedTemplate(task, assignee.get().getFullName());
            sendNotification(
                assigneeId,
                String.format("New Task: %s", task.getTitle()),
                message,
                "TASK_ASSIGNED",
                task.getId(),
                assignee.get().getEmail()
            );
        } catch (Exception e) {
            log.error("Error sending task assignment notification", e);
        }
    }
    
    public void notifyDeadlineSoon(TaskEntity task, Long userId) {
        try {
            long daysUntilDeadline = templateUtil.calculateDaysUntilDeadline(task.getDueDate());
            
            String message = templateUtil.getDeadlineSoonTemplate(task, daysUntilDeadline);
            sendNotification(
                userId,
                String.format("Deadline Soon: %s", task.getTitle()),
                message,
                "DEADLINE_SOON",
                task.getId(),
                null
            );
        } catch (Exception e) {
            log.error("Error sending deadline soon notification", e);
        }
    }
    
    public void notifyOverdue(TaskEntity task, Long userId) {
        try {
            long daysOverdue = templateUtil.calculateDaysOverdue(task.getDueDate());
            
            String message = templateUtil.getTaskOverdueTemplate(task, daysOverdue);
            sendNotification(
                userId,
                String.format("Overdue: %s", task.getTitle()),
                message,
                "TASK_OVERDUE",
                task.getId(),
                null
            );
        } catch (Exception e) {
            log.error("Error sending task overdue notification", e);
        }
    }
    
    public void notifyStatusChange(TaskEntity task, Status oldStatus, Long userId) {
        try {
            String changerName = userRepository.findById(userId)
                .map(UserEntity::getFullName)
                .orElse("a user");
                
            String message = templateUtil.getStatusChangeTemplate(task, oldStatus, task.getStatus(), changerName);
            sendNotification(
                task.getAssigneeId(),
                String.format("Status Updated: %s", task.getTitle()),
                message,
                "STATUS_CHANGED",
                task.getId(),
                null
            );
        } catch (Exception e) {
            log.error("Error sending status change notification", e);
        }
    }

    public void notifyImportantTask(TaskEntity task) {
        try {
            String message = templateUtil.getImportantTaskTemplate(task);
            sendNotification(
                task.getAssigneeId(),
                String.format("Important Task: %s", task.getTitle()),
                message,
                "IMPORTANT_TASK",
                task.getId(),
                null
            );
        } catch (Exception e) {
            log.error("Error sending important task notification", e);
        }
    }
    
    private void sendNotification(Long userId, String title, String message, String type, Long taskId, String email) {
        try {
            Map<String, Object> notificationRequest = new HashMap<>();
            notificationRequest.put("userId", userId);
            notificationRequest.put("title", title);
            notificationRequest.put("message", message);
            notificationRequest.put("type", type);
            notificationRequest.put("relatedEntityType", "TASK");
            notificationRequest.put("relatedEntityId", taskId);
            
            if (email != null && !email.isBlank()) {
                notificationRequest.put("recipientEmail", email);
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(notificationRequest, headers);
            
            restTemplate.postForEntity(notificationServiceUrl, request, String.class);
            log.debug("Notification sent successfully for task: {}", taskId);
        } catch (Exception e) {
            log.error("Failed to send notification for task: {}", taskId, e);
        }
    }
}
