package com.jk.labs.redis.pubsub.case_tracking.orders.api;

import com.jk.labs.redis.pubsub.case_tracking.orders.api.response.CustomerOrder;
import com.jk.labs.redis.pubsub.case_tracking.orders.api.response.CustomerOrdersResponse;
import com.jk.labs.redis.pubsub.case_tracking.orders.api.response.OrderCreatedResponse;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CustomerOrdersResp;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.GetOrdersForCustomerCtx;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.OrderResp;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerOrderApiMapper {

    public CustomerOrdersResponse toOrdersResponse(GetOrdersForCustomerCtx ctx, CustomerOrdersResp resp) {
        List<CustomerOrder> orders = resp.orders().stream().map(this::toCustomerOrder).toList();
        return new CustomerOrdersResponse(ctx.req().accountNumber(), orders.size(), orders);
    }

    public OrderCreatedResponse toCreatedResponse(OrderResp resp) {
        return new OrderCreatedResponse(
                resp.orderId(),
                resp.orderNumber(),
                resp.accountNumber(),
                resp.channel(),
                resp.vin(),
                resp.orderType(),
                resp.orderStatus(),
                resp.createdAt());
    }

    private CustomerOrder toCustomerOrder(OrderResp resp) {
        return new CustomerOrder(
                resp.orderId(),
                resp.orderNumber(),
                resp.accountNumber(),
                resp.channel(),
                resp.vin(),
                resp.orderType(),
                resp.orderStatus(),
                resp.createdAt());
    }
}
