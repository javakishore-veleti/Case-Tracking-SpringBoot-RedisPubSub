package com.jk.labs.redis.pubsub.case_tracking.fulfillment.handlers;

import com.jk.labs.redis.pubsub.case_tracking.fulfillment.dto.OrderCreatedSubscriptionCtx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;

@Component
public class FulfillmentCacheHandler {

    private static final Logger log = LoggerFactory.getLogger(FulfillmentCacheHandler.class);
    private static final String INDEX_KEY = "case-fulfillment:cache-index";
    private static final String ACCOUNT_KEY_PREFIX = "case-fulfillment:account:";

    private final StringRedisTemplate redis;

    public FulfillmentCacheHandler(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public int evictForAccount(OrderCreatedSubscriptionCtx ctx) {
        String accountNumber = ctx.event().accountNumber();
        String suffix = ":" + accountNumber;
        Set<String> indexed = redis.opsForSet().members(INDEX_KEY);
        int removed = 0;
        if (indexed != null && !indexed.isEmpty()) {
            String[] matches = indexed.stream()
                    .filter(key -> key.endsWith(suffix))
                    .toArray(String[]::new);
            if (matches.length > 0) {
                Long deleted = redis.delete(Arrays.asList(matches));
                redis.opsForSet().remove(INDEX_KEY, (Object[]) matches);
                removed += deleted == null ? 0 : deleted.intValue();
            }
        }
        Boolean accountKeyRemoved = redis.delete(ACCOUNT_KEY_PREFIX + accountNumber);
        if (Boolean.TRUE.equals(accountKeyRemoved)) {
            removed++;
        }
        log.info("fulfillment cache eviction for account {} removed {} entries", accountNumber, removed);
        return removed;
    }
}
