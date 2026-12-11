package com.jk.labs.redis.pubsub.case_tracking.quals.facades.customerqual.tasks;

import com.jk.labs.redis.pubsub.case_tracking.quals.clients.CustomerOrdersClient;
import com.jk.labs.redis.pubsub.case_tracking.quals.dao.CustomerQualDao;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualCtx;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualResp;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.GetCustomerQualsCacheEntry;
import com.jk.labs.redis.pubsub.case_tracking.quals.handlers.CustomerQualCacheHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class GetCustomerQualsTask {

    private static final Logger log = LoggerFactory.getLogger(GetCustomerQualsTask.class);

    private final CustomerQualDao customerQualDao;
    private final CustomerQualCacheHandler customerQualCacheHandler;
    private final CustomerOrdersClient customerOrdersClient;

    public GetCustomerQualsTask(
            CustomerQualDao customerQualDao,
            CustomerQualCacheHandler customerQualCacheHandler,
            CustomerOrdersClient customerOrdersClient) {
        this.customerQualDao = customerQualDao;
        this.customerQualCacheHandler = customerQualCacheHandler;
        this.customerOrdersClient = customerOrdersClient;
    }

    public CustomerQualResp execute(CustomerQualCtx ctx) {
        return customerQualCacheHandler.get(ctx).map(cached -> {
            log.info("quals cache hit channel={} accountNumber={} count={}",
                    ctx.req().channel(), ctx.req().accountNumber(), cached.qualifications().size());
            return cached;
        }).orElseGet(() -> {
            String ordersJson = customerOrdersClient.getOrders(ctx);
            CustomerQualResp loaded = customerQualDao.findCustomerQuals(ctx);
            customerQualCacheHandler.put(ctx, new GetCustomerQualsCacheEntry(loaded, ordersJson));
            log.info("quals cache miss channel={} accountNumber={} loaded={}",
                    ctx.req().channel(), ctx.req().accountNumber(), loaded.qualifications().size());
            return loaded;
        });
    }
}
