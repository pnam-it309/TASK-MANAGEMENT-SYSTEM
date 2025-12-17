package com.example.monitoringservice.service.impl;

import com.example.monitoringservice.service.AlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailAlertService implements AlertService {

    private final JavaMailSender mailSender;

    @Value("${monitoring.alert.email.enabled:false}")
    private boolean emailAlertsEnabled;

    @Value("${monitoring.alert.email.from:monitoring@example.com}")
    private String fromEmail;

    @Value("${monitoring.alert.email.to:admin@example.com}")
    private String toEmail;

    @Override
    @Async
    public void sendAlert(String title, String message, AlertLevel level) {
        if (!emailAlertsEnabled) {
            return;
        }

        try {
            SimpleMailMessage email = new SimpleMailMessage();
            email.setFrom(fromEmail);
            email.setTo(toEmail.split(","));
            email.setSubject(String.format("[%s] %s", level, title));
            email.setText(message);

            mailSender.send(email);
            log.debug("Email alert sent: {} - {}", title, message);
        } catch (Exception e) {
            log.error("Failed to send email alert", e);
        }
    }
}
