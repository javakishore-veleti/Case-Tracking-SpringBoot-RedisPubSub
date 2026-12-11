package com.jk.labs.redis.pubsub.case_tracking.quals.clients;

import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualCtx;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CustomerOrdersClient {

    private final RestClient ordersApiRestClient;

    public CustomerOrdersClient(RestClient ordersApiRestClient) {
        this.ordersApiRestClient = ordersApiRestClient;
    }

    public String getOrders(CustomerQualCtx ctx) {
        String body = ordersApiRestClient.get()
                .uri("/api/v1/customers/{accountNumber}/orders", ctx.req().accountNumber())
                .retrieve()
                .body(String.class);
        if (body == null || body.isBlank()) {
            throw new IllegalStateException("Orders API returned an empty body for " + ctx.req().accountNumber());
        }
        return body;
    }
}
