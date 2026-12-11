package com.jk.labs.redis.pubsub.case_tracking.orders.handlers.redis.publish;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.OrderCreatedEvent;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.OrderResp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class OrderCreatedPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedPublisher.class);

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final String channel;

    public OrderCreatedPublisher(
            StringRedisTemplate redis,
            ObjectMapper objectMapper,
            @Value("${app.redis.channel.order-created}") String channel) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.channel = channel;
    }

    public void publish(OrderResp order) {
        OrderCreatedEvent event = new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                "ORDER_CREATED",
                order.accountNumber(),
                order.channel(),
                order.orderNumber(),
                order.vin(),
                Instant.now().toString());
        try {
            redis.convertAndSend(channel, objectMapper.writeValueAsString(event));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to serialize order-created event", ex);
        }
        log.info("published ORDER_CREATED on {} for order {} account {}",
                channel, order.orderNumber(), order.accountNumber());
    }
}
