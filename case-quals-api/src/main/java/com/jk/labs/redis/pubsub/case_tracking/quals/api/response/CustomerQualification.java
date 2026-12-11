package com.jk.labs.redis.pubsub.case_tracking.quals.api.response;

import java.time.LocalDate;

public record CustomerQualification(
        String qualId,
        String accountNumber,
        String channel,
        String vin,
        String qualCode,
        String qualName,
        String qualStatus,
        String programCode,
        LocalDate effectiveOn,
        LocalDate expiresOn) {
}
