package com.example.notificationservice.template;

import com.example.notificationservice.model.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class DefaultNotificationTemplate extends BaseNotificationTemplate {
    
    @Override
    public String getSubject(Notification notification) {
        return notification.getTitle() != null ? notification.getTitle() : "New Notification";
    }
    
    @Override
    public String getContent(Notification notification) {
        return String.format("""
            <html>
                <body>
                    <h2>%s</h2>
                    <p>%s</p>
                    %s
                </body>
            </html>
            """.stripIndent(),
            notification.getTitle(),
            notification.getMessage(),
            notification.getRelatedEntityId() != null ? 
                String.format("<p><a href=\"%s/entities/%s\">View Details</a></p>", 
                    getBaseUrl(), notification.getRelatedEntityId()) : ""
        );
    }
}
