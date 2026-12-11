package com.jk.labs.redis.pubsub.case_tracking.orders.facades.customerorder;

import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CreateOrderCtx;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CustomerOrdersResp;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.GetOrdersForCustomerCtx;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.OrderResp;
import com.jk.labs.redis.pubsub.case_tracking.orders.facades.customerorder.tasks.CreateOrderTask;
import com.jk.labs.redis.pubsub.case_tracking.orders.facades.customerorder.tasks.GetOrdersForCustomerTask;
import org.springframework.stereotype.Component;

@Component
public class CustomerOrderFacade {

    private final GetOrdersForCustomerTask getOrdersForCustomerTask;
    private final CreateOrderTask createOrderTask;

    public CustomerOrderFacade(
            GetOrdersForCustomerTask getOrdersForCustomerTask,
            CreateOrderTask createOrderTask) {
        this.getOrdersForCustomerTask = getOrdersForCustomerTask;
        this.createOrderTask = createOrderTask;
    }

    public CustomerOrdersResp getOrdersForCustomer(GetOrdersForCustomerCtx ctx) {
        return getOrdersForCustomerTask.execute(ctx);
    }

    public OrderResp createOrders(CreateOrderCtx ctx) {
        return createOrderTask.execute(ctx);
    }
}
