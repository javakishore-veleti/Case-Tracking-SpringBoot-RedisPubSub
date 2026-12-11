package com.jk.labs.redis.pubsub.case_tracking.quals.api;

import com.jk.labs.redis.pubsub.case_tracking.quals.api.response.CustomerQualificationsResponse;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualCtx;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualResp;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.GetCustomerQualsReq;
import com.jk.labs.redis.pubsub.case_tracking.quals.facades.customerqual.CustomerQualFacade;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customer-quals")
public class CustomerQualApi {

    private final CustomerQualFacade customerQualFacade;
    private final CustomerQualApiMapper customerQualApiMapper;

    public CustomerQualApi(CustomerQualFacade customerQualFacade, CustomerQualApiMapper customerQualApiMapper) {
        this.customerQualFacade = customerQualFacade;
        this.customerQualApiMapper = customerQualApiMapper;
    }

    @GetMapping
    public CustomerQualificationsResponse getCustomerQuals(
            @RequestParam String channel,
            @RequestParam String accountNumber) {
        if (channel == null || channel.isBlank() || accountNumber == null || accountNumber.isBlank()) {
            throw new InvalidRequestException("channel and accountNumber are required");
        }
        CustomerQualCtx ctx = new CustomerQualCtx(new GetCustomerQualsReq(channel, accountNumber));
        CustomerQualResp resp = customerQualFacade.getCustomerQuals(ctx);
        return customerQualApiMapper.toApiResponse(ctx, resp);
    }
}
