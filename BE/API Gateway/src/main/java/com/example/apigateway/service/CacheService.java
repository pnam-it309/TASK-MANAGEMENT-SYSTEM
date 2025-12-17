package com.example.apigateway.service;

import com.example.apigateway.config.CacheConfig;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

@Service
public class CacheService {

    private final CacheManager cacheManager;

    public CacheService(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    /**
     * Get a value from cache or compute it if not present
     * @param cacheName Name of the cache
     * @param key Cache key
     * @param valueLoader Function to compute the value if not in cache
     * @param <T> Type of the value
     * @return Cached or computed value
     */
    public <T> T getOrCompute(String cacheName, Object key, Callable<T> valueLoader) {
        try {
            Cache cache = getCache(cacheName);
            return cache.get(key, valueLoader);
        } catch (Exception e) {
            try {
                return valueLoader.call();
            } catch (Exception ex) {
                throw new RuntimeException("Error computing value", ex);
            }
        }
    }

    /**
     * Reactive version of getOrCompute
     */
    public <T> Mono<T> getOrComputeAsync(String cacheName, Object key, Supplier<Mono<T>> valueLoader) {
        return Mono.fromCallable(() -> {
            Cache cache = getCache(cacheName);
            Cache.ValueWrapper valueWrapper = cache.get(key);
            if (valueWrapper != null) {
                @SuppressWarnings("unchecked")
                T value = (T) valueWrapper.get();
                return value;
            }
            return null;
        }).flatMap(cachedValue -> {
            if (cachedValue != null) {
                return Mono.just(cachedValue);
            }
            return valueLoader.get().doOnNext(value -> {
                if (value != null) {
                    getCache(cacheName).put(key, value);
                }
            });
        });
    }

    /**
     * Invalidate a specific key in the cache
     */
    public void evict(String cacheName, Object key) {
        Cache cache = getCache(cacheName);
        if (cache != null) {
            cache.evict(key);
        }
    }

    /**
     * Invalidate all entries in a cache
     */
    public void evictAll(String cacheName) {
        Cache cache = getCache(cacheName);
        if (cache != null) {
            cache.clear();
        }
    }

    private Cache getCache(String cacheName) {
        return Objects.requireNonNull(cacheManager.getCache(cacheName), 
            "Cache " + cacheName + " not found");
    }
}
