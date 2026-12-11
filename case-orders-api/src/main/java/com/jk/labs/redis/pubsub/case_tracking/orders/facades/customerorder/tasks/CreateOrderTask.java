package com.jk.labs.redis.pubsub.case_tracking.orders.facades.customerorder.tasks;

import com.jk.labs.redis.pubsub.case_tracking.orders.dao.CustomerOrderDao;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CreateOrderCtx;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.OrderResp;
import com.jk.labs.redis.pubsub.case_tracking.orders.handlers.CustomerOrderCacheHandler;
import com.jk.labs.redis.pubsub.case_tracking.orders.handlers.redis.publish.OrderCreatedPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class CreateOrderTask {

    private static final Logger log = LoggerFactory.getLogger(CreateOrderTask.class);

    private final CustomerOrderDao customerOrderDao;
    private final CustomerOrderCacheHandler customerOrderCacheHandler;
    private final OrderCreatedPublisher orderCreatedPublisher;

    public CreateOrderTask(
            CustomerOrderDao customerOrderDao,
            CustomerOrderCacheHandler customerOrderCacheHandler,
            OrderCreatedPublisher orderCreatedPublisher) {
        this.customerOrderDao = customerOrderDao;
        this.customerOrderCacheHandler = customerOrderCacheHandler;
        this.orderCreatedPublisher = orderCreatedPublisher;
    }

    public OrderResp execute(CreateOrderCtx ctx) {
        OrderResp created = customerOrderDao.insertOrder(ctx);
        customerOrderCacheHandler.evict(ctx);
        orderCreatedPublisher.publish(created);
        log.info("created order {} for account {}", created.orderNumber(), created.accountNumber());
        return created;
    }
}
