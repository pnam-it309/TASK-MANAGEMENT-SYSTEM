package com.example.apigateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Collections;
import java.util.Set;

@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(LoggingFilter.class);
    private static final String START_TIME = "startTime";
    private static final String X_RESPONSE_TIME = "X-Response-Time";
    private static final String X_FORWARDED_FOR = "X-Forwarded-For";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().toString();
        String method = request.getMethod().name();
        String ip = getClientIp(request);
        
        // Log request
        logger.info("Incoming request: {} {} from IP: {}", method, path, ip);
        logger.debug("Request headers: {}", request.getHeaders());
        
        // Add start time attribute
        exchange.getAttributes().put(START_TIME, System.currentTimeMillis());
        
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            // Calculate and log response time
            Long startTime = exchange.getAttribute(START_TIME);
            if (startTime != null) {
                long executeTime = System.currentTimeMillis() - startTime;
                exchange.getResponse().getHeaders().add(X_RESPONSE_TIME, executeTime + "ms");
                
                // Log response
                int statusCode = exchange.getResponse().getStatusCode() != null ? 
                    exchange.getResponse().getStatusCode().value() : 0;
                
                logger.info("Request completed: {} {} - Status: {} - Time: {}ms", 
                    method, path, statusCode, executeTime);
                
                // Log slow requests
                if (executeTime > 1000) {
                    logger.warn("Slow request detected: {} {} took {}ms", 
                        method, path, executeTime);
                }
            }
        }));
    }
    
    private String getClientIp(ServerHttpRequest request) {
        String ip = request.getHeaders().getFirst(X_FORWARDED_FOR);
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddress() != null ? 
                request.getRemoteAddress().getAddress().getHostAddress() : "";
        }
        return ip;
    }
    
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
