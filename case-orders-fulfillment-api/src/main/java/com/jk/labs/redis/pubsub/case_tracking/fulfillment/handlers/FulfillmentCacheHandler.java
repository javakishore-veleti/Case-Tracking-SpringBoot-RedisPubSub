package com.jk.labs.redis.pubsub.case_tracking.fulfillment.handlers;

import com.jk.labs.redis.pubsub.case_tracking.fulfillment.dto.OrderCreatedSubscriptionCtx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class FulfillmentCacheHandler {

    private static final Logger log = LoggerFactory.getLogger(FulfillmentCacheHandler.class);
    private static final String KEY_PREFIX = "case-orders-fulfillment-api:orders:cachekey:";

    private final StringRedisTemplate redis;

    public FulfillmentCacheHandler(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public int evictForAccount(OrderCreatedSubscriptionCtx ctx) {
        String key = KEY_PREFIX + ctx.event().accountNumber();
        Boolean removed = redis.delete(key);
        log.info("deleted fulfillment cache key {}", key);
        return Boolean.TRUE.equals(removed) ? 1 : 0;
    }
}
