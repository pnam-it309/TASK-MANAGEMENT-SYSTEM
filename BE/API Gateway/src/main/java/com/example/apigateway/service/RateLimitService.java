package com.example.apigateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RateLimitService {

    private static final String RATE_LIMIT_SCRIPT =
            "local key = KEYS[1]\n" +
                    "local maxRequests = tonumber(ARGV[1])\n" +
                    "local windowStart = tonumber(ARGV[2])\n" +
                    "local currentTime = tonumber(ARGV[3])\n" +
                    "local windowInSeconds = tonumber(ARGV[4])\n" +
                    "\n" +
                    "-- Remove old requests that are outside the current window\n" +
                    "redis.call('ZREMRANGEBYSCORE', key, 0, windowStart)\n" +
                    "\n" +
                    "-- Get current request count\n" +
                    "local current = redis.call('ZCARD', key)\n" +
                    "\n" +
                    "-- If under the limit, add the new request\n" +
                    "if current < maxRequests then\n" +
                    "    redis.call('ZADD', key, currentTime, currentTime .. '-' .. math.random())\n" +
                    "    redis.call('EXPIRE', key, windowInSeconds)\n" +
                    "    return 1\n" +
                    "else\n" +
                    "    return 0\n" +
                    "end";

    private final ReactiveStringRedisTemplate redisTemplate;
    private final RedisScript<Long> rateLimitScript = RedisScript.of(RATE_LIMIT_SCRIPT, Long.class);

    /**
     * Check if the request is allowed based on rate limiting
     * @param key Rate limit key (e.g., user ID or IP)
     * @param limit Maximum number of requests
     * @param window Time window
     * @return Mono containing true if request is allowed, false otherwise
     */
    public Mono<Boolean> isAllowed(String key, int limit, Duration window) {
        long currentTime = Instant.now().toEpochMilli();
        long windowStart = currentTime - window.toMillis();

        return redisTemplate.execute(rateLimitScript,
                        List.of(key),
                        List.of(String.valueOf(limit),
                                String.valueOf(windowStart),
                                String.valueOf(currentTime),
                                String.valueOf(window.getSeconds())))
                .next() // Flux -> Mono
                .defaultIfEmpty(0L)
                .map(result -> result == 1L)
                .onErrorResume(e -> {
                    log.error("Error executing rate limit script", e);
                    return Mono.just(true); // Fail open - allow request on error
                });
    }

    /**
     * Check rate limit for a user
     * @param userId User ID
     * @return Mono containing true if request is allowed
     */
    public Mono<Boolean> checkUserRateLimit(String userId) {
        // 100 requests per minute per user by default
        return isAllowed("rate_limit:user:" + userId, 100, Duration.ofMinutes(1));
    }

    /**
     * Check rate limit for an IP address
     * @param ipAddress IP address
     * @return Mono containing true if request is allowed
     */
    public Mono<Boolean> checkIpRateLimit(String ipAddress) {
        // 500 requests per minute per IP by default
        return isAllowed("rate_limit:ip:" + ipAddress, 500, Duration.ofMinutes(1));
    }

    /**
     * Get remaining requests for a key
     * @param key Rate limit key
     * @param limit Maximum number of requests
     * @param window Time window
     * @return Mono containing the number of remaining requests
     */
    public Mono<Long> getRemainingRequests(String key, int limit, Duration window) {
        long currentTime = Instant.now().toEpochMilli();
        long windowStart = currentTime - window.toMillis();

        return redisTemplate.opsForZSet()
                .count(key,
                        Range.rightOpen((double) windowStart, (double) currentTime))
                .map(count -> Math.max(0, limit - count))
                .defaultIfEmpty((long) limit);
    }
}