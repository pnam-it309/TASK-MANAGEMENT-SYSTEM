package com.example.apigateway.event;

import com.example.apigateway.sse.SseEmitterService;
import com.example.apigateway.websocket.WebSocketService;
import com.example.apigateway.dto.NotificationDto;
import com.example.apigateway.event.NotificationCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final SseEmitterService sseEmitterService;
    private final WebSocketService webSocketService;

    @Async
    @EventListener
    public void handleNotificationCreatedEvent(NotificationCreatedEvent event) {
        NotificationDto notification = event.getNotification();
        String userId = notification.getUserId();
        
        log.debug("Sending real-time notification to user {}: {}", userId, notification);
        
        // Send via SSE
        sseEmitterService.sendEvent(userId, "notification", notification);
        
        // Also send via WebSocket for clients that support it
        webSocketService.sendToUser(userId, "notifications", notification);
    }
}
