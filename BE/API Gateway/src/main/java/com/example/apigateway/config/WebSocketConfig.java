package com.example.apigateway.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Enable a simple in-memory message broker
        config.enableSimpleBroker(
            "/topic",  // For general topics
            "/queue"   // For user-specific messages (prefixed with /user)
        );
        
        // Set the application destination prefix
        config.setApplicationDestinationPrefixes("/ws");
        
        // Configure user destination prefix for user-specific messages
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Register the WebSocket endpoint
        registry.addEndpoint("/ws-endpoint")
                .setAllowedOriginPatterns("*")
                .withSockJS()
                .setSuppressCors(true);
        
        // Register a fallback endpoint without SockJS for native WebSocket clients
        registry.addEndpoint("/ws-endpoint")
                .setAllowedOriginPatterns("*");
    }
}
