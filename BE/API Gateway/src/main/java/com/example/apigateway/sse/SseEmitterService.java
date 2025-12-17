package com.example.apigateway.sse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Service
@RequiredArgsConstructor
public class SseEmitterService {

    // Store emitters by user ID
    private final Map<String, CopyOnWriteArrayList<SseEmitter>> userEmitters = new ConcurrentHashMap<>();
    
    // Default timeout: 2 hours
    private static final long DEFAULT_TIMEOUT = 1000L * 60 * 60 * 2;

    /**
     * Create a new SSE connection for a user
     * @param userId The ID of the user
     * @return SseEmitter instance
     */
    public SseEmitter createConnection(String userId) {
        SseEmitter emitter = new SseEmitter(DEFAULT_TIMEOUT);
        
        // Add to user's emitter list
        userEmitters.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>()).add(emitter);
        
        // Configure completion and timeout handlers
        emitter.onCompletion(() -> removeEmitter(userId, emitter));
        emitter.onTimeout(() -> {
            log.debug("SSE connection timeout for user {}", userId);
            emitter.complete();
            removeEmitter(userId, emitter);
        });
        
        // Send initial event
        try {
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data("SSE connection established"));
        } catch (IOException e) {
            log.error("Error sending initial SSE event", e);
        }
        
        log.debug("Created new SSE connection for user {}", userId);
        return emitter;
    }
    
    /**
     * Send an event to a specific user
     * @param userId The ID of the user to send the event to
     * @param event The event name
     * @param data The event data
     */
    public void sendEvent(String userId, String event, Object data) {
        CopyOnWriteArrayList<SseEmitter> emitters = userEmitters.get(userId);
        if (emitters != null) {
            emitters.forEach(emitter -> {
                try {
                    emitter.send(SseEmitter.event()
                            .name(event)
                            .data(data));
                } catch (IOException e) {
                    log.debug("Error sending SSE event to user {}: {}", userId, e.getMessage());
                    emitter.completeWithError(e);
                    removeEmitter(userId, emitter);
                }
            });
        }
    }
    
    /**
     * Broadcast an event to all connected users
     * @param event The event name
     * @param data The event data
     */
    public void broadcast(String event, Object data) {
        userEmitters.forEach((userId, emitters) -> {
            emitters.forEach(emitter -> {
                try {
                    emitter.send(SseEmitter.event()
                            .name(event)
                            .data(data));
                } catch (IOException e) {
                    log.debug("Error broadcasting SSE event to user {}: {}", userId, e.getMessage());
                    emitter.completeWithError(e);
                    removeEmitter(userId, emitter);
                }
            });
        });
    }
    
    /**
     * Remove a specific emitter for a user
     */
    private void removeEmitter(String userId, SseEmitter emitter) {
        CopyOnWriteArrayList<SseEmitter> emitters = userEmitters.get(userId);
        if (emitters != null) {
            emitters.remove(emitter);
            if (emitters.isEmpty()) {
                userEmitters.remove(userId);
                log.debug("Removed last SSE connection for user {}", userId);
            }
        }
    }
    
    /**
     * Clean up dead connections periodically
     */
    @Scheduled(fixedRate = 300000) // Run every 5 minutes
    public void cleanUpDeadConnections() {
        log.debug("Cleaning up dead SSE connections");
        userEmitters.forEach((userId, emitters) -> {
            emitters.removeIf(emitter -> {
                boolean isDead = emitter == null || emitter.getTimeout() < 0;
                if (isDead) {
                    log.debug("Removing dead SSE connection for user {}", userId);
                }
                return isDead;
            });
            
            if (emitters.isEmpty()) {
                userEmitters.remove(userId);
                log.debug("Removed all dead SSE connections for user {}", userId);
            }
        });
    }
    
    /**
     * Close all connections for a user
     * @param userId The ID of the user
     */
    public void closeConnections(String userId) {
        CopyOnWriteArrayList<SseEmitter> emitters = userEmitters.remove(userId);
        if (emitters != null) {
            emitters.forEach(emitter -> {
                try {
                    emitter.complete();
                } catch (Exception e) {
                    log.debug("Error completing SSE emitter for user {}", userId, e);
                }
            });
            log.debug("Closed all SSE connections for user {}", userId);
        }
    }
}
