package com.example.apigateway.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service("customWebSocketService")
@RequiredArgsConstructor
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Send a message to a specific user
     * @param userId The ID of the user to send the message to
     * @param destination The destination topic/queue
     * @param payload The message payload
     */
    public void sendToUser(String userId, String destination, Object payload) {
        String userDestination = String.format("/user/%s/%s", userId, destination);
        messagingTemplate.convertAndSend(userDestination, payload);
        log.debug("Sent WebSocket message to user {} at {}: {}", userId, userDestination, payload);
    }

    /**
     * Broadcast a message to all subscribers of a topic
     * @param topic The topic to broadcast to
     * @param payload The message payload
     */
    public void broadcast(String topic, Object payload) {
        String destination = "/topic/" + topic;
        messagingTemplate.convertAndSend(destination, payload);
        log.debug("Broadcasted WebSocket message to topic {}: {}", destination, payload);
    }

    /**
     * Send a message to a specific queue
     * @param queue The queue to send the message to
     * @param payload The message payload
     */
    public void sendToQueue(String queue, Object payload) {
        String destination = "/queue/" + queue;
        messagingTemplate.convertAndSend(destination, payload);
        log.debug("Sent WebSocket message to queue {}: {}", destination, payload);
    }
}
