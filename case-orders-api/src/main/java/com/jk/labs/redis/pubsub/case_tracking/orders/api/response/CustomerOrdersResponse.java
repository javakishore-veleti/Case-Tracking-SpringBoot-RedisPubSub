package com.jk.labs.redis.pubsub.case_tracking.orders.api.response;

import java.util.List;

public record CustomerOrdersResponse(String accountNumber, int count, List<CustomerOrder> orders) {
}
