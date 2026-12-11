package com.jk.labs.redis.pubsub.case_tracking.orders.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateOrderRequest(
        @NotBlank String accountNumber,
        @NotBlank String channel,
        @NotBlank @Size(max = 17) String vin,
        @NotBlank String orderType) {
}
