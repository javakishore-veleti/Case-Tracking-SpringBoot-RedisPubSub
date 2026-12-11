package com.jk.labs.redis.pubsub.case_tracking.quals.handlers.redis.subscribers.order_create;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.OrderCreatedEvent;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.OrderCreatedSubscriptionCtx;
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
    private final ClearCustomerQualCacheTask clearCustomerQualCacheTask;

    public OrderCreatedEventHandler(
            ObjectMapper objectMapper,
            ClearCustomerQualCacheTask clearCustomerQualCacheTask) {
        this.objectMapper = objectMapper;
        this.clearCustomerQualCacheTask = clearCustomerQualCacheTask;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("case-quals-api received order-created event: {}", body);
        OrderCreatedEvent event = readEvent(body);
        if (event == null || !ORDER_CREATED.equals(event.eventType())) {
            log.info("case-quals-api ignored event because it is not ORDER_CREATED");
            return;
        }
        if (event.accountNumber() == null || event.accountNumber().isBlank()) {
            log.warn("case-quals-api ignored ORDER_CREATED event with no account number");
            return;
        }
        clearCustomerQualCacheTask.execute(new OrderCreatedSubscriptionCtx(event));
    }

    private OrderCreatedEvent readEvent(String body) {
        try {
            return objectMapper.readValue(body, OrderCreatedEvent.class);
        } catch (JsonProcessingException ex) {
            log.warn("case-quals-api could not read order-created payload");
            return null;
        }
    }
}
