package com.example.notificationservice.service.impl;

import com.example.notificationservice.dto.NotificationRequest;
import com.example.notificationservice.model.entity.Notification;
import com.example.notificationservice.repository.NotificationRepository;
import com.example.notificationservice.service.EmailService;
import com.example.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final com.example.notificationservice.factory.NotificationTemplateFactory templateFactory;

    @Override
    @Transactional
    public Notification createNotification(NotificationRequest request) {
        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());
        try {
            notification.setType(Notification.NotificationType.valueOf(request.getType()));
        } catch (IllegalArgumentException | NullPointerException e) {
            notification.setType(Notification.NotificationType.SYSTEM);
        }
        
        if (request.getRelatedEntityType() != null) {
            try {
                notification.setRelatedEntityType(Notification.RelatedEntityType.valueOf(request.getRelatedEntityType()));
            } catch (IllegalArgumentException e) {
                // Ignore invalid related entity type
            }
        }
        
        notification.setRelatedEntityId(request.getRelatedEntityId());
        notification.setRecipientEmail(request.getRecipientEmail());
        
        Notification savedNotification = notificationRepository.save(notification);
        
        // Send email notification asynchronously
        if (savedNotification.getRecipientEmail() != null) {
            sendEmailNotification(savedNotification);
        }
        
        return savedNotification;
    }

    @Override
    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setRead(true);
            notificationRepository.save(notification);
        });
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> unreadNotifications = notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId);
        unreadNotifications.forEach(notification -> notification.setRead(true));
        notificationRepository.saveAll(unreadNotifications);
    }

    @Override
    public void sendEmailNotification(Notification notification) {
        try {
            Map<String, Object> variables = templateFactory.createTemplateVariables(notification);
            String templateName = templateFactory.getTemplateName(notification.getType());
            
            com.example.notificationservice.dto.EmailRequest emailRequest = com.example.notificationservice.dto.EmailRequest.builder()
                .to(notification.getRecipientEmail())
                .subject(notification.getTitle())
                .templateName(templateName)
                .variables(variables)
                .build();
            
            emailService.sendEmail(emailRequest);
            
            // Update email sent status
            notification.setEmailSent(true);
            notificationRepository.save(notification);
        } catch (Exception e) {
            // Log the error
            System.err.println("Failed to send email notification: " + e.getMessage());
        }
    }
}