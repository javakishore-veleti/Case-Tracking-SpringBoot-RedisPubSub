package com.jk.labs.redis.pubsub.case_tracking.fulfillment.handlers.redis.subscribers.order_create;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jk.labs.redis.pubsub.case_tracking.fulfillment.dto.OrderCreatedEvent;
import com.jk.labs.redis.pubsub.case_tracking.fulfillment.dto.OrderCreatedSubscriptionCtx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class OrderCreatedEventHandler implements MessageListener {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedEventHandler.class);
    private static final String ORDER_CREATED = "ORDER_CREATED";

    private final ObjectMapper objectMapper;
    private final ClearFulfillmentCacheTask clearFulfillmentCacheTask;

    public OrderCreatedEventHandler(
            ObjectMapper objectMapper,
            ClearFulfillmentCacheTask clearFulfillmentCacheTask) {
        this.objectMapper = objectMapper;
        this.clearFulfillmentCacheTask = clearFulfillmentCacheTask;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("case-orders-fulfillment-api received order-created event: {}", body);
        OrderCreatedEvent event = readEvent(body);
        if (event == null || !ORDER_CREATED.equals(event.eventType())) {
            log.info("case-orders-fulfillment-api ignored event because it is not ORDER_CREATED");
            return;
        }
        if (event.accountNumber() == null || event.accountNumber().isBlank()) {
            log.warn("case-orders-fulfillment-api ignored ORDER_CREATED event with no account number");
            return;
        }
        clearFulfillmentCacheTask.execute(new OrderCreatedSubscriptionCtx(event));
    }

    private OrderCreatedEvent readEvent(String body) {
        try {
            return objectMapper.readValue(body, OrderCreatedEvent.class);
        } catch (JsonProcessingException ex) {
            log.warn("case-orders-fulfillment-api could not read order-created payload");
            return null;
        }
    }
}
