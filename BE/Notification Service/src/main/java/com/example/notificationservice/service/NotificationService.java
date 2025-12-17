package com.example.notificationservice.service;

import com.example.notificationservice.dto.NotificationRequest;
import com.example.notificationservice.model.entity.Notification;

import java.util.List;

public interface NotificationService {
    Notification createNotification(NotificationRequest request);
    List<Notification> getUserNotifications(Long userId);
    List<Notification> getUnreadNotifications(Long userId);
    void markAsRead(Long notificationId);
    void markAllAsRead(Long userId);
    void sendEmailNotification(Notification notification);
}