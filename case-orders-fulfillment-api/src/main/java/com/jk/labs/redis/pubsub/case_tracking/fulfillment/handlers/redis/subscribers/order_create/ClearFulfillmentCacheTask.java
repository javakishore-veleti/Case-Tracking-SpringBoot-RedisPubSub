package com.jk.labs.redis.pubsub.case_tracking.fulfillment.handlers.redis.subscribers.order_create;

import com.jk.labs.redis.pubsub.case_tracking.fulfillment.dto.OrderCreatedSubscriptionCtx;
import com.jk.labs.redis.pubsub.case_tracking.fulfillment.handlers.FulfillmentCacheHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ClearFulfillmentCacheTask {

    private static final Logger log = LoggerFactory.getLogger(ClearFulfillmentCacheTask.class);

    private final FulfillmentCacheHandler fulfillmentCacheHandler;

    public ClearFulfillmentCacheTask(FulfillmentCacheHandler fulfillmentCacheHandler) {
        this.fulfillmentCacheHandler = fulfillmentCacheHandler;
    }

    public void execute(OrderCreatedSubscriptionCtx ctx) {
        int removed = fulfillmentCacheHandler.evictForAccount(ctx);
        log.info("deleted case-orders-fulfillment-api:orders:cachekey:{} removed={}",
                ctx.event().accountNumber(), removed);
    }
}
