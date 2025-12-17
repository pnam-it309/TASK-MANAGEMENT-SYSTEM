package com.example.apigateway.controller;

import com.example.apigateway.sse.SseEmitterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationSseController {

    private final SseEmitterService sseEmitterService;

    /**
     * Subscribe to server-sent events for notifications
     */
    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribeToNotifications(@AuthenticationPrincipal Jwt principal) {
        String userId = principal.getSubject();
        log.debug("New SSE subscription from user {}", userId);
        return sseEmitterService.createConnection(userId);
    }
}
