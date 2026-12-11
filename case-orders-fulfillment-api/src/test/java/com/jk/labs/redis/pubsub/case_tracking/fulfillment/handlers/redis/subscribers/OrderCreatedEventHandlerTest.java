package com.jk.labs.redis.pubsub.case_tracking.fulfillment.handlers.redis.subscribers;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.DefaultMessage;

import java.nio.charset.StandardCharsets;

class OrderCreatedEventHandlerTest {

    @Test
    void logsOrderCreatedPayload() {
        OrderCreatedEventHandler handler = new OrderCreatedEventHandler();
        byte[] channel = "case-tracking:order-created".getBytes(StandardCharsets.UTF_8);
        byte[] body = "{\"eventType\":\"ORDER_CREATED\",\"accountNumber\":\"ACC-1001\"}"
                .getBytes(StandardCharsets.UTF_8);

        handler.onMessage(new DefaultMessage(channel, body), null);
    }
}
