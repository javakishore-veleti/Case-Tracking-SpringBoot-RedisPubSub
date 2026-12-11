package com.jk.labs.redis.pubsub.case_tracking.orders.facades.customerorder.tasks;

import com.jk.labs.redis.pubsub.case_tracking.orders.dao.CustomerOrderDao;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CustomerOrdersResp;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.GetOrdersForCustomerCtx;
import com.jk.labs.redis.pubsub.case_tracking.orders.handlers.CustomerOrderCacheHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class GetOrdersForCustomerTask {

    private static final Logger log = LoggerFactory.getLogger(GetOrdersForCustomerTask.class);

    private final CustomerOrderDao customerOrderDao;
    private final CustomerOrderCacheHandler customerOrderCacheHandler;

    public GetOrdersForCustomerTask(
            CustomerOrderDao customerOrderDao,
            CustomerOrderCacheHandler customerOrderCacheHandler) {
        this.customerOrderDao = customerOrderDao;
        this.customerOrderCacheHandler = customerOrderCacheHandler;
    }

    public CustomerOrdersResp execute(GetOrdersForCustomerCtx ctx) {
        return customerOrderCacheHandler.get(ctx).map(cached -> {
            log.info("orders cache hit accountNumber={} count={}",
                    ctx.req().accountNumber(), cached.orders().size());
            return cached;
        }).orElseGet(() -> {
            CustomerOrdersResp loaded = customerOrderDao.findOrdersForCustomer(ctx);
            customerOrderCacheHandler.put(ctx, loaded);
            log.info("orders cache miss accountNumber={} loaded={}",
                    ctx.req().accountNumber(), loaded.orders().size());
            return loaded;
        });
    }
}
