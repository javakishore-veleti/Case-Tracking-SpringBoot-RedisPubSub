package com.jk.labs.redis.pubsub.case_tracking.orders.dto;

import java.util.List;

public record CustomerOrdersResp(List<OrderResp> orders) {
}
