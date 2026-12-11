package com.jk.labs.redis.pubsub.case_tracking.fulfillment.handlers.redis.subscribers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class OrderCreatedEventHandler implements MessageListener {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedEventHandler.class);

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("case-orders-fulfillment-api received order-created event: {}", body);
    }
}
