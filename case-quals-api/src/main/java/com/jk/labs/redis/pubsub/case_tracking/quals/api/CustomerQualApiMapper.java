package com.jk.labs.redis.pubsub.case_tracking.quals.api;

import com.jk.labs.redis.pubsub.case_tracking.quals.api.response.CustomerQualification;
import com.jk.labs.redis.pubsub.case_tracking.quals.api.response.CustomerQualificationsResponse;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualCtx;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualItem;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualResp;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerQualApiMapper {

    public CustomerQualificationsResponse toApiResponse(CustomerQualCtx ctx, CustomerQualResp resp) {
        List<CustomerQualification> qualifications = resp.qualifications().stream()
                .map(this::toApiItem)
                .toList();
        return new CustomerQualificationsResponse(
                ctx.req().channel(),
                ctx.req().accountNumber(),
                qualifications.size(),
                qualifications);
    }

    private CustomerQualification toApiItem(CustomerQualItem item) {
        return new CustomerQualification(
                item.qualId(),
                item.accountNumber(),
                item.channel(),
                item.vin(),
                item.qualCode(),
                item.qualName(),
                item.qualStatus(),
                item.programCode(),
                item.effectiveOn(),
                item.expiresOn());
    }
}
