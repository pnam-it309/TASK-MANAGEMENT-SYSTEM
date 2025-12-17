package com.example.notificationservice.template;

import com.example.notificationservice.model.entity.Notification;
import java.util.Map;

public interface NotificationTemplate {
    String getSubject(Notification notification);
    String getContent(Notification notification);
    Map<String, Object> getTemplateVariables(Notification notification);
}
