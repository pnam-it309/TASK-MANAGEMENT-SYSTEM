package com.example.monitoringservice.service.impl;

import com.example.monitoringservice.service.AlertService;
import com.slack.api.Slack;
import com.slack.api.webhook.Payload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@Slf4j
@RequiredArgsConstructor
public class SlackAlertService implements AlertService {

    @Value("${monitoring.alert.slack.enabled:false}")
    private boolean slackAlertsEnabled;

    @Value("${monitoring.alert.slack.webhook-url:}")
    private String webhookUrl;

    @Value("${monitoring.alert.slack.channel:#monitoring-alerts}")
    private String channel;

    @Override
    @Async
    public void sendAlert(String title, String message, AlertLevel level) {
        if (!slackAlertsEnabled || webhookUrl == null || webhookUrl.isEmpty()) {
            return;
        }

        try {
            String emoji = getEmojiForLevel(level);
            String formattedMessage = String.format("%s *[%s]* %s\n>%s", 
                emoji, level, title, message);

            Payload payload = Payload.builder()
                .text(formattedMessage)
                .build();

            Slack.getInstance().send(webhookUrl, payload);
            log.debug("Slack alert sent: {} - {}", title, message);
        } catch (IOException e) {
            log.error("Failed to send Slack alert", e);
        }
    }

    private String getEmojiForLevel(AlertLevel level) {
        switch (level) {
            case CRITICAL:
                return ":fire:";
            case ERROR:
                return ":x:";
            case WARNING:
                return ":warning:";
            case INFO:
            default:
                return ":information_source:";
        }
    }
}
