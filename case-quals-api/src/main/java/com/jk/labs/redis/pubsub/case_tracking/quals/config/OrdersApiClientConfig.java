package com.jk.labs.redis.pubsub.case_tracking.quals.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class OrdersApiClientConfig {

    @Bean
    public RestClient ordersApiRestClient(@Value("${orders-api.base-url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }
}
