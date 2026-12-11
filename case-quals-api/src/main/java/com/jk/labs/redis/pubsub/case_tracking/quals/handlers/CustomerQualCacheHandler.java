package com.jk.labs.redis.pubsub.case_tracking.quals.handlers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualCtx;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualResp;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.OrderCreatedSubscriptionCtx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CustomerQualCacheHandler {

    private static final Logger log = LoggerFactory.getLogger(CustomerQualCacheHandler.class);
    private static final String INDEX_KEY = "case-quals:cache-index";

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final long ttlSeconds;

    public CustomerQualCacheHandler(
            StringRedisTemplate redis,
            ObjectMapper objectMapper,
            @Value("${app.cache.ttl-seconds}") long ttlSeconds) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.ttlSeconds = ttlSeconds;
    }

    public Optional<CustomerQualResp> get(CustomerQualCtx ctx) {
        String key = key(ctx);
        String json = redis.opsForValue().get(key);
        if (json == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(json, CustomerQualResp.class));
        } catch (JsonProcessingException ex) {
            log.warn("discarding unreadable quals cache entry {}", key);
            redis.delete(key);
            redis.opsForSet().remove(INDEX_KEY, key);
            return Optional.empty();
        }
    }

    public void put(CustomerQualCtx ctx, CustomerQualResp resp) {
        String key = key(ctx);
        try {
            redis.opsForValue().set(key, objectMapper.writeValueAsString(resp), Duration.ofSeconds(ttlSeconds));
            redis.opsForSet().add(INDEX_KEY, key);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to cache customer quals", ex);
        }
    }

    public int evictForAccount(OrderCreatedSubscriptionCtx ctx) {
        String suffix = ":" + ctx.event().accountNumber();
        Set<String> keys = redis.opsForSet().members(INDEX_KEY);
        if (keys == null || keys.isEmpty()) {
            return 0;
        }
        Set<String> matches = keys.stream()
                .filter(key -> key.endsWith(suffix))
                .collect(Collectors.toSet());
        if (matches.isEmpty()) {
            return 0;
        }
        Long deleted = redis.delete(matches);
        redis.opsForSet().remove(INDEX_KEY, matches.toArray());
        return deleted == null ? 0 : deleted.intValue();
    }

    private String key(CustomerQualCtx ctx) {
        return "case-quals:customer-quals:" + ctx.req().channel() + ":" + ctx.req().accountNumber();
    }
}
