package com.jk.labs.redis.pubsub.case_tracking.orders.facades.customerorder.tasks;

import com.jk.labs.redis.pubsub.case_tracking.orders.dao.CustomerOrderDao;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CustomerOrdersResp;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.GetOrdersForCustomerCtx;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.GetOrdersForCustomerReq;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.OrderResp;
import com.jk.labs.redis.pubsub.case_tracking.orders.handlers.CustomerOrderCacheHandler;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetOrdersForCustomerTaskTest {

    private final CustomerOrderDao dao = mock(CustomerOrderDao.class);
    private final CustomerOrderCacheHandler cache = mock(CustomerOrderCacheHandler.class);
    private final GetOrdersForCustomerTask task = new GetOrdersForCustomerTask(dao, cache);

    @Test
    void returnsCachedOrdersWithoutCallingDao() {
        GetOrdersForCustomerCtx ctx = ctx();
        CustomerOrdersResp cached = new CustomerOrdersResp(List.of(order()));
        when(cache.get(ctx)).thenReturn(Optional.of(cached));

        CustomerOrdersResp actual = task.execute(ctx);

        assertSame(cached, actual);
        verify(dao, never()).findOrdersForCustomer(ctx);
    }

    @Test
    void loadsOrdersAndCachesThemOnMiss() {
        GetOrdersForCustomerCtx ctx = ctx();
        CustomerOrdersResp loaded = new CustomerOrdersResp(List.of(order()));
        when(cache.get(ctx)).thenReturn(Optional.empty());
        when(dao.findOrdersForCustomer(ctx)).thenReturn(loaded);

        CustomerOrdersResp actual = task.execute(ctx);

        assertEquals(1, actual.orders().size());
        verify(cache).put(ctx, loaded);
    }

    private static GetOrdersForCustomerCtx ctx() {
        return new GetOrdersForCustomerCtx(new GetOrdersForCustomerReq("ACC-1001"));
    }

    private static OrderResp order() {
        return new OrderResp(
                "ord-1", "ORD-0001", "ACC-1001", "WEB", "1G1ORD00000000001",
                "PARTS", "OPEN", Instant.parse("2026-01-01T10:00:00Z"));
    }
}
