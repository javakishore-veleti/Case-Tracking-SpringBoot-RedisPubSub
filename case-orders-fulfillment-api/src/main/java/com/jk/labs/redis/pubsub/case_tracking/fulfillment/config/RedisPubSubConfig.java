package com.jk.labs.redis.pubsub.case_tracking.fulfillment.config;

import com.jk.labs.redis.pubsub.case_tracking.fulfillment.handlers.redis.subscribers.order_create.OrderCreatedEventHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Configuration
public class RedisPubSubConfig {

    @Bean
    public RedisMessageListenerContainer orderCreatedListenerContainer(
            RedisConnectionFactory connectionFactory,
            OrderCreatedEventHandler orderCreatedEventHandler,
            @Value("${app.redis.channel.order-created}") String channel) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(orderCreatedEventHandler, new ChannelTopic(channel));
        return container;
    }
}
