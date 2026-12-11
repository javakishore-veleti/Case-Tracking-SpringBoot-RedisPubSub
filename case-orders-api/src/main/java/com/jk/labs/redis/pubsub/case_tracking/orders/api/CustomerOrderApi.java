package com.jk.labs.redis.pubsub.case_tracking.orders.api;

import com.jk.labs.redis.pubsub.case_tracking.orders.api.request.CreateOrderRequest;
import com.jk.labs.redis.pubsub.case_tracking.orders.api.response.CustomerOrdersResponse;
import com.jk.labs.redis.pubsub.case_tracking.orders.api.response.OrderCreatedResponse;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CreateOrderCtx;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CreateOrderReq;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CustomerOrdersResp;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.GetOrdersForCustomerCtx;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.GetOrdersForCustomerReq;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.OrderResp;
import com.jk.labs.redis.pubsub.case_tracking.orders.facades.customerorder.CustomerOrderFacade;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class CustomerOrderApi {

    private final CustomerOrderFacade customerOrderFacade;
    private final CustomerOrderApiMapper customerOrderApiMapper;

    public CustomerOrderApi(CustomerOrderFacade customerOrderFacade, CustomerOrderApiMapper customerOrderApiMapper) {
        this.customerOrderFacade = customerOrderFacade;
        this.customerOrderApiMapper = customerOrderApiMapper;
    }

    @GetMapping("/customers/{accountNumber}/orders")
    public CustomerOrdersResponse getOrdersForCustomer(@PathVariable String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new InvalidRequestException("accountNumber is required");
        }
        GetOrdersForCustomerCtx ctx = new GetOrdersForCustomerCtx(new GetOrdersForCustomerReq(accountNumber));
        CustomerOrdersResp resp = customerOrderFacade.getOrdersForCustomer(ctx);
        return customerOrderApiMapper.toOrdersResponse(ctx, resp);
    }

    @PostMapping("/orders")
    public ResponseEntity<OrderCreatedResponse> createOrders(@Valid @RequestBody CreateOrderRequest request) {
        CreateOrderCtx ctx = new CreateOrderCtx(new CreateOrderReq(
                request.accountNumber(),
                request.channel(),
                request.vin(),
                request.orderType()));
        OrderResp resp = customerOrderFacade.createOrders(ctx);
        return ResponseEntity.status(HttpStatus.CREATED).body(customerOrderApiMapper.toCreatedResponse(resp));
    }
}
