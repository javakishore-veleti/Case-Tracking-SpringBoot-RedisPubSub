package com.jk.labs.redis.pubsub.case_tracking.quals.api.response;

import java.util.List;

public record CustomerQualificationsResponse(
        String channel,
        String accountNumber,
        int count,
        List<CustomerQualification> qualifications) {
}
