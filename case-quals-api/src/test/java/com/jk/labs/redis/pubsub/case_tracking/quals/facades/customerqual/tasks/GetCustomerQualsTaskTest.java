package com.jk.labs.redis.pubsub.case_tracking.quals.facades.customerqual.tasks;

import com.jk.labs.redis.pubsub.case_tracking.quals.clients.CustomerOrdersClient;
import com.jk.labs.redis.pubsub.case_tracking.quals.dao.CustomerQualDao;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualCtx;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualItem;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualResp;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.GetCustomerQualsCacheEntry;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.GetCustomerQualsReq;
import com.jk.labs.redis.pubsub.case_tracking.quals.handlers.CustomerQualCacheHandler;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetCustomerQualsTaskTest {

    private final CustomerQualDao dao = mock(CustomerQualDao.class);
    private final CustomerQualCacheHandler cache = mock(CustomerQualCacheHandler.class);
    private final CustomerOrdersClient ordersClient = mock(CustomerOrdersClient.class);
    private final GetCustomerQualsTask task = new GetCustomerQualsTask(dao, cache, ordersClient);

    @Test
    void returnsCachedQualsWithoutCallingDao() {
        CustomerQualCtx ctx = ctx();
        CustomerQualResp cached = new CustomerQualResp(List.of(item("QUAL-0001")));
        when(cache.get(ctx)).thenReturn(Optional.of(cached));

        CustomerQualResp actual = task.execute(ctx);

        assertSame(cached, actual);
        verify(dao, never()).findCustomerQuals(ctx);
        verify(ordersClient, never()).getOrders(ctx);
    }

    @Test
    void loadsQualsAndCachesThemOnMiss() {
        CustomerQualCtx ctx = ctx();
        CustomerQualResp loaded = new CustomerQualResp(List.of(item("QUAL-0001"), item("QUAL-0002")));
        when(cache.get(ctx)).thenReturn(Optional.empty());
        when(ordersClient.getOrders(ctx)).thenReturn("{\"accountNumber\":\"ACC-1001\",\"count\":1,\"orders\":[]}");
        when(dao.findCustomerQuals(ctx)).thenReturn(loaded);

        CustomerQualResp actual = task.execute(ctx);

        assertEquals(2, actual.qualifications().size());
        verify(ordersClient).getOrders(ctx);
        verify(cache).put(ctx, new GetCustomerQualsCacheEntry(
                loaded, "{\"accountNumber\":\"ACC-1001\",\"count\":1,\"orders\":[]}"));
    }

    private static CustomerQualCtx ctx() {
        return new CustomerQualCtx(new GetCustomerQualsReq("WEB", "ACC-1001"));
    }

    private static CustomerQualItem item(String qualId) {
        return new CustomerQualItem(
                qualId, "ACC-1001", "WEB", "1G1QUAL0000000001",
                "ONSTAR-0001", "OnStar Connected Services", "ACTIVE", "ONSTAR",
                LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1));
    }
}
