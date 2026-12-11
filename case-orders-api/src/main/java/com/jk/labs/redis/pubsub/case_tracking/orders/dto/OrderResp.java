package com.jk.labs.redis.pubsub.case_tracking.orders.dto;

import java.time.Instant;

public record OrderResp(
        String orderId,
        String orderNumber,
        String accountNumber,
        String channel,
        String vin,
        String orderType,
        String orderStatus,
        Instant createdAt) {
}
