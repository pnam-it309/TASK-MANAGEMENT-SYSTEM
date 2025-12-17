package com.example.apigateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class CacheConfig {

    @Value("${cache.default-ttl:300}")
    private long defaultTtl;

    public static final String USER_CACHE = "user-cache";
    public static final String TASK_CACHE = "task-cache";
    public static final String PROJECT_CACHE = "project-cache";
    public static final String SESSION_CACHE = "session-cache";
    public static final String RATE_LIMIT_CACHE = "rate-limit-cache";

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(defaultTtl))
                .disableCachingNullValues()
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()));

        // Define specific cache configurations
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        
        // User cache - longer TTL as user data changes less frequently
        cacheConfigurations.put(USER_CACHE, defaultConfig.entryTtl(Duration.ofHours(1)));
        
        // Task cache - shorter TTL as tasks might be updated frequently
        cacheConfigurations.put(TASK_CACHE, defaultConfig.entryTtl(Duration.ofMinutes(10)));
        
        // Project cache - medium TTL
        cacheConfigurations.put(PROJECT_CACHE, defaultConfig.entryTtl(Duration.ofMinutes(30)));
        
        // Session cache - default TTL for user sessions (30 minutes)
        cacheConfigurations.put(SESSION_CACHE, defaultConfig.entryTtl(Duration.ofMinutes(30)));
        
        // Rate limit cache - very short TTL (1 minute)
        cacheConfigurations.put(RATE_LIMIT_CACHE, defaultConfig.entryTtl(Duration.ofMinutes(1)));

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }
}
