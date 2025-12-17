package com.example.apigateway.websocket;

import com.example.apigateway.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Slf4j
@Controller
@RequiredArgsConstructor
public class WebSocketController {

    private final WebSocketService webSocketService;

    /**
     * Handle subscription to user-specific notifications
     */
    @SubscribeMapping("/queue/notifications")
    public void handleNotificationSubscription(Principal principal) {
        String userId = principal.getName();
        log.info("User {} subscribed to notifications", userId);
    }

    /**
     * Handle notification acknowledgment
     */
    @MessageMapping("/notifications/{notificationId}/ack")
    @SendToUser("/queue/notifications/ack")
    public ApiResponse<String> acknowledgeNotification(
            @DestinationVariable String notificationId,
            Principal principal) {
        String userId = principal.getName();
        log.info("User {} acknowledged notification {}", userId, notificationId);
        // Note: Actual DB update should be done via REST API to Notification Service
        return ApiResponse.success("Notification acknowledged");
    }

    /**
     * Handle task updates subscription
     */
    @SubscribeMapping("/topic/tasks/{taskId}")
    public void handleTaskSubscription(
            @DestinationVariable String taskId,
            @Header("simpSessionId") String sessionId) {
        log.info("Session {} subscribed to updates for task {}", sessionId, taskId);
    }

    /**
     * Handle project updates subscription
     */
    @SubscribeMapping("/topic/projects/{projectId}")
    public void handleProjectSubscription(
            @DestinationVariable String projectId,
            @Header("simpSessionId") String sessionId) {
        log.info("Session {} subscribed to updates for project {}", sessionId, projectId);
    }

    /**
     * Handle user presence
     */
    @MessageMapping("/user/presence")
    public void handleUserPresence(
            UserPresenceMessage message,
            Principal principal) {
        String userId = principal.getName();
        log.info("User {} is {}", userId, message.isOnline() ? "online" : "offline");
        
        // Broadcast presence to team members or relevant users
        webSocketService.broadcast("presence/" + userId, message);
    }

    // Inner class for presence messages
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UserPresenceMessage {
        private boolean online;
        private Long lastSeenAt;
    }
}
