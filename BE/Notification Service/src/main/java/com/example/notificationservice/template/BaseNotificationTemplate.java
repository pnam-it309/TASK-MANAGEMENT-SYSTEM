package com.example.notificationservice.template;

import com.example.notificationservice.model.entity.Notification;
import java.util.HashMap;
import java.util.Map;

public abstract class BaseNotificationTemplate implements NotificationTemplate {
    
    @Override
    public Map<String, Object> getTemplateVariables(Notification notification) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("title", notification.getTitle());
        variables.put("message", notification.getMessage());
        variables.put("notificationType", notification.getType().name());
        variables.put("createdAt", notification.getCreatedAt());
        
        if (notification.getRelatedEntityType() != null) {
            variables.put("entityType", notification.getRelatedEntityType().name());
        }
        if (notification.getRelatedEntityId() != null) {
            variables.put("entityId", notification.getRelatedEntityId());
        }
        
        return variables;
    }
    
    protected String getBaseUrl() {
        return "https://your-app.com";
    }
}
