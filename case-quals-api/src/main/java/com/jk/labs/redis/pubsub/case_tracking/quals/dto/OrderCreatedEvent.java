package com.jk.labs.redis.pubsub.case_tracking.quals.dto;

public record OrderCreatedEvent(
        String eventId,
        String eventType,
        String accountNumber,
        String channel,
        String orderNumber,
        String vin,
        String publishedAt) {
}
