package com.jk.labs.redis.pubsub.case_tracking.quals.handlers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualCtx;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualResp;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.GetCustomerQualsCacheEntry;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.OrderCreatedSubscriptionCtx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
public class CustomerQualCacheHandler {

    private static final Logger log = LoggerFactory.getLogger(CustomerQualCacheHandler.class);
    private static final String KEY_PREFIX = "case-quals-api:quals:cachekey:";

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final long evictionTimeMillis;

    public CustomerQualCacheHandler(
            StringRedisTemplate redis,
            ObjectMapper objectMapper,
            @Value("${feature.toggles.caching.get_customer_quals.eviction_time}") long evictionTimeMillis) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.evictionTimeMillis = evictionTimeMillis;
    }

    public Optional<CustomerQualResp> get(CustomerQualCtx ctx) {
        String key = key(ctx);
        String json = redis.opsForValue().get(key);
        if (json == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(json, GetCustomerQualsCacheEntry.class).quals());
        } catch (JsonProcessingException ex) {
            log.warn("discarding unreadable quals cache entry {}", key);
            redis.delete(key);
            return Optional.empty();
        }
    }

    public void put(CustomerQualCtx ctx, GetCustomerQualsCacheEntry entry) {
        String key = key(ctx);
        try {
            redis.opsForValue().set(key, objectMapper.writeValueAsString(entry), Duration.ofMillis(evictionTimeMillis));
            log.info("stored quals cache key {} evictionTimeMillis={}", key, evictionTimeMillis);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to cache customer quals", ex);
        }
    }

    public int evictForAccount(OrderCreatedSubscriptionCtx ctx) {
        String key = key(ctx.event().accountNumber());
        Boolean removed = redis.delete(key);
        log.info("deleted quals cache key {}", key);
        return Boolean.TRUE.equals(removed) ? 1 : 0;
    }

    private String key(CustomerQualCtx ctx) {
        return key(ctx.req().accountNumber());
    }

    private String key(String accountNumber) {
        return KEY_PREFIX + accountNumber;
    }
}
