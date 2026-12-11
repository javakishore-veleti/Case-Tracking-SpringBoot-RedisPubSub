package com.jk.labs.redis.pubsub.case_tracking.quals.dto;

import java.time.LocalDate;

public record CustomerQualItem(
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
