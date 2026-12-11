package com.jk.labs.redis.pubsub.case_tracking.orders.facades.customerorder.tasks;

import com.jk.labs.redis.pubsub.case_tracking.orders.dao.CustomerOrderDao;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CreateOrderCtx;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CreateOrderReq;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.OrderResp;
import com.jk.labs.redis.pubsub.case_tracking.orders.handlers.CustomerOrderCacheHandler;
import com.jk.labs.redis.pubsub.case_tracking.orders.handlers.redis.publish.OrderCreatedPublisher;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CreateOrderTaskTest {

    private final CustomerOrderDao dao = mock(CustomerOrderDao.class);
    private final CustomerOrderCacheHandler cache = mock(CustomerOrderCacheHandler.class);
    private final OrderCreatedPublisher publisher = mock(OrderCreatedPublisher.class);
    private final CreateOrderTask task = new CreateOrderTask(dao, cache, publisher);

    @Test
    void insertsOrderEvictsCacheAndPublishesEvent() {
        CreateOrderCtx ctx = new CreateOrderCtx(new CreateOrderReq("ACC-1001", "WEB", "1G1ORD00000000001", "PARTS"));
        OrderResp created = new OrderResp(
                "ord-new", "ORD-NEW", "ACC-1001", "WEB", "1G1ORD00000000001",
                "PARTS", "CREATED", Instant.parse("2026-12-11T12:00:00Z"));
        when(dao.insertOrder(ctx)).thenReturn(created);

        OrderResp actual = task.execute(ctx);

        assertSame(created, actual);
        verify(cache).evict(ctx);
        verify(publisher).publish(created);
    }
}
