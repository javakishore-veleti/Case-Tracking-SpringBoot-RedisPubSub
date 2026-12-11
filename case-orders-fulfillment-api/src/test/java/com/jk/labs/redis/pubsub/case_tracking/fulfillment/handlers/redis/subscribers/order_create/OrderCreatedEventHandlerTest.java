package com.jk.labs.redis.pubsub.case_tracking.fulfillment.handlers.redis.subscribers.order_create;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jk.labs.redis.pubsub.case_tracking.fulfillment.dto.OrderCreatedEvent;
import com.jk.labs.redis.pubsub.case_tracking.fulfillment.dto.OrderCreatedSubscriptionCtx;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.DefaultMessage;

import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class OrderCreatedEventHandlerTest {

    private final ClearFulfillmentCacheTask task = mock(ClearFulfillmentCacheTask.class);
    private final OrderCreatedEventHandler handler = new OrderCreatedEventHandler(new ObjectMapper(), task);

    @Test
    void clearsFulfillmentCacheForTheAccountOnTheEvent() {
        byte[] channel = "case-tracking:order-created".getBytes(StandardCharsets.UTF_8);
        byte[] body = """
                {"eventId":"evt-1","eventType":"ORDER_CREATED","accountNumber":"ACC-1001","channel":"WEB","orderNumber":"ORD-1","vin":"1G1ORD00000000001","publishedAt":"2026-12-11T12:00:00Z"}
                """.getBytes(StandardCharsets.UTF_8);

        handler.onMessage(new DefaultMessage(channel, body), null);

        verify(task).execute(new OrderCreatedSubscriptionCtx(
                new OrderCreatedEvent("evt-1", "ORDER_CREATED", "ACC-1001", "WEB", "ORD-1", "1G1ORD00000000001", "2026-12-11T12:00:00Z")));
    }
}
