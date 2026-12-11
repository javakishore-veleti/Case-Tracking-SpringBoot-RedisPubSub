package com.jk.labs.redis.pubsub.case_tracking.orders.api.response;

import java.time.Instant;

public record OrderCreatedResponse(
        String orderId,
        String orderNumber,
        String accountNumber,
        String channel,
        String vin,
        String orderType,
        String orderStatus,
        Instant createdAt) {
}
