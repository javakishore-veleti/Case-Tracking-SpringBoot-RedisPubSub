package com.jk.labs.redis.pubsub.case_tracking.quals.facades.customerqual;

import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualCtx;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualResp;
import com.jk.labs.redis.pubsub.case_tracking.quals.facades.customerqual.tasks.GetCustomerQualsTask;
import org.springframework.stereotype.Component;

@Component
public class CustomerQualFacade {

    private final GetCustomerQualsTask getCustomerQualsTask;

    public CustomerQualFacade(GetCustomerQualsTask getCustomerQualsTask) {
        this.getCustomerQualsTask = getCustomerQualsTask;
    }

    public CustomerQualResp getCustomerQuals(CustomerQualCtx ctx) {
        return getCustomerQualsTask.execute(ctx);
    }
}
