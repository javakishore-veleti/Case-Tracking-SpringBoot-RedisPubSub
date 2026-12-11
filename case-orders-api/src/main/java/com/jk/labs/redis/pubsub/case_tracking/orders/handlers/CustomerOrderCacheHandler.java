package com.jk.labs.redis.pubsub.case_tracking.orders.handlers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CreateOrderCtx;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CustomerOrdersResp;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.GetOrdersForCustomerCtx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
public class CustomerOrderCacheHandler {

    private static final Logger log = LoggerFactory.getLogger(CustomerOrderCacheHandler.class);
    private static final String KEY_PREFIX = "case-orders-api:orders:cachekey:";

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final long ttlSeconds;

    public CustomerOrderCacheHandler(
            StringRedisTemplate redis,
            ObjectMapper objectMapper,
            @Value("${app.cache.ttl-seconds}") long ttlSeconds) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.ttlSeconds = ttlSeconds;
    }

    public Optional<CustomerOrdersResp> get(GetOrdersForCustomerCtx ctx) {
        String key = key(ctx.req().accountNumber());
        String json = redis.opsForValue().get(key);
        if (json == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(json, CustomerOrdersResp.class));
        } catch (JsonProcessingException ex) {
            log.warn("discarding unreadable orders cache entry {}", key);
            redis.delete(key);
            return Optional.empty();
        }
    }

    public void put(GetOrdersForCustomerCtx ctx, CustomerOrdersResp resp) {
        try {
            redis.opsForValue().set(
                    key(ctx.req().accountNumber()),
                    objectMapper.writeValueAsString(resp),
                    Duration.ofSeconds(ttlSeconds));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to cache customer orders", ex);
        }
    }

    public void evict(CreateOrderCtx ctx) {
        String key = key(ctx.req().accountNumber());
        redis.delete(key);
        log.info("evicted orders cache for account {}", ctx.req().accountNumber());
    }

    private String key(String accountNumber) {
        return KEY_PREFIX + accountNumber;
    }
}
