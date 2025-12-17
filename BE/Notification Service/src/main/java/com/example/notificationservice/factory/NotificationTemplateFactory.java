package com.example.notificationservice.factory;

import com.example.notificationservice.model.entity.Notification;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class NotificationTemplateFactory {

    public Map<String, Object> createTemplateVariables(Notification notification) {
        Map<String, Object> variables = new HashMap<>();
        
        // Common variables for all notification types
        variables.put("title", notification.getTitle());
        variables.put("message", notification.getMessage());
        variables.put("notificationType", notification.getType().name());
        variables.put("createdAt", notification.getCreatedAt());
        
        // Add entity-specific variables
        if (notification.getRelatedEntityType() != null && notification.getRelatedEntityId() != null) {
            variables.put("entityType", notification.getRelatedEntityType().name());
            variables.put("entityId", notification.getRelatedEntityId());
        }
        
        return variables;
    }
    
    public String getTemplateName(Notification.NotificationType type) {
        return switch (type) {
            case TASK_ASSIGNED -> "task-assigned";
            case DEADLINE_SOON -> "deadline-soon";
            case TASK_COMPLETED -> "task-completed";
            case MENTION -> "mention";
            case SYSTEM -> "system-notification";
            default -> "default-notification";
        };
    }
}
