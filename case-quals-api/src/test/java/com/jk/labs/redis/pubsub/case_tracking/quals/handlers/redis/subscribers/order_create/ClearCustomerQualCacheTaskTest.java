package com.jk.labs.redis.pubsub.case_tracking.quals.handlers.redis.subscribers.order_create;

import com.jk.labs.redis.pubsub.case_tracking.quals.dto.OrderCreatedEvent;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.OrderCreatedSubscriptionCtx;
import com.jk.labs.redis.pubsub.case_tracking.quals.handlers.CustomerQualCacheHandler;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClearCustomerQualCacheTaskTest {

    private final CustomerQualCacheHandler cache = mock(CustomerQualCacheHandler.class);
    private final ClearCustomerQualCacheTask task = new ClearCustomerQualCacheTask(cache);

    @Test
    void clearsQualCacheForTheAccountOnTheEvent() {
        OrderCreatedSubscriptionCtx ctx = new OrderCreatedSubscriptionCtx(
                new OrderCreatedEvent("evt-1", "ORDER_CREATED", "ACC-1001", "WEB", "ORD-1", "1G1ORD00000000001", "2026-12-11T12:00:00Z"));
        when(cache.evictForAccount(ctx)).thenReturn(3);

        task.execute(ctx);

        verify(cache).evictForAccount(ctx);
    }
}
