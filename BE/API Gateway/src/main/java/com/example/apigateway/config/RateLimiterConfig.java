package com.example.apigateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import reactor.core.publisher.Mono;

@Configuration
public class RateLimiterConfig {

    @Bean
    @Primary
    public KeyResolver apiKeyResolver() {
        // Rate limit by user IP address
        return exchange -> {
            String hostAddress = java.util.Optional.ofNullable(exchange.getRequest().getRemoteAddress())
                .map(addr -> addr.getAddress().getHostAddress())
                .orElse("anonymous");
            return Mono.just(hostAddress);
        };
    }

    @Bean
    public KeyResolver userKeyResolver() {
        // Rate limit by authenticated user (JWT subject)
        return exchange -> {
            String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            if (userId == null) {
                return Mono.just("anonymous");
            }
            return Mono.just(userId);
        };
    }

    @Bean("defaultRateLimiter")
    @Primary
    public RedisRateLimiter defaultRateLimiter() {
        // 10 requests per second, burst of 20
        return new RedisRateLimiter(10, 20);
    }

    @Bean("userRateLimiter")
    public RedisRateLimiter userRateLimiter() {
        // 5 requests per second, burst of 10 for user-specific endpoints
        return new RedisRateLimiter(5, 10);
    }
}
