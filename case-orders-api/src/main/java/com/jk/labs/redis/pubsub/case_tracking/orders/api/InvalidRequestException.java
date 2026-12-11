package com.jk.labs.redis.pubsub.case_tracking.orders.api;

public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
