package com.example.notificationservice.template;

import com.example.notificationservice.model.entity.Notification;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class TaskAssignedTemplate extends BaseNotificationTemplate {
    
    @Override
    public String getSubject(Notification notification) {
        return String.format("New Task Assigned: %s", notification.getTitle());
    }
    
    @Override
    public String getContent(Notification notification) {
        Map<String, Object> variables = getTemplateVariables(notification);
        
        return String.format("""
            <html>
                <body>
                    <h2>🎯 New Task Assigned</h2>
                    <p>You have been assigned a new task:</p>
                    <p><strong>%s</strong></p>
                    <p>%s</p>
                    <p><a href="%s/tasks/%s">View Task</a></p>
                </body>
            </html>
            """.stripIndent(),
            notification.getTitle(),
            notification.getMessage(),
            getBaseUrl(),
            notification.getRelatedEntityId()
        );
    }
    
    @Override
    public Map<String, Object> getTemplateVariables(Notification notification) {
        Map<String, Object> variables = super.getTemplateVariables(notification);
        variables.put("actionUrl", String.format("%s/tasks/%s", getBaseUrl(), notification.getRelatedEntityId()));
        return variables;
    }
}
