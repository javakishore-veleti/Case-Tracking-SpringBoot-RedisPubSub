package com.jk.labs.redis.pubsub.case_tracking.quals.handlers.redis.subscribers.order_create;

import com.jk.labs.redis.pubsub.case_tracking.quals.dto.OrderCreatedSubscriptionCtx;
import com.jk.labs.redis.pubsub.case_tracking.quals.handlers.CustomerQualCacheHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ClearCustomerQualCacheTask {

    private static final Logger log = LoggerFactory.getLogger(ClearCustomerQualCacheTask.class);

    private final CustomerQualCacheHandler customerQualCacheHandler;

    public ClearCustomerQualCacheTask(CustomerQualCacheHandler customerQualCacheHandler) {
        this.customerQualCacheHandler = customerQualCacheHandler;
    }

    public void execute(OrderCreatedSubscriptionCtx ctx) {
        int removed = customerQualCacheHandler.evictForAccount(ctx);
        log.info("cleared {} customer qual cache entries for account {}",
                removed, ctx.event().accountNumber());
    }
}
