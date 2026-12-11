package com.jk.labs.redis.pubsub.case_tracking.orders.dto;

public record CreateOrderReq(String accountNumber, String channel, String vin, String orderType) {
}
