package com.wassimo.delivery.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "wassimo.events";
    public static final String DEAD_EXCHANGE = "wassimo.events.dead";
    public static final String QUEUE = "deliveries.order-events";
    public static final String DEAD_QUEUE = "deliveries.order-events.dead";
    public static final String ROUTING_KEY = "order.ready";

    @Bean
    public JacksonJsonMessageConverter jacksonJsonMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper);
    }

    @Bean
    public Declarables topology() {
        TopicExchange exchange = new TopicExchange(EXCHANGE, true, false);
        TopicExchange deadExchange = new TopicExchange(DEAD_EXCHANGE, true, false);

        Queue deadQueue = QueueBuilder.durable(DEAD_QUEUE).build();
        Queue queue = QueueBuilder.durable(QUEUE)
                .withArgument("x-dead-letter-exchange", DEAD_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DEAD_QUEUE)
                .build();

        Binding binding = BindingBuilder.bind(queue).to(exchange).with(ROUTING_KEY);
        Binding deadBinding = BindingBuilder.bind(deadQueue).to(deadExchange).with(DEAD_QUEUE);

        return new Declarables(exchange, deadExchange, queue, deadQueue, binding, deadBinding);
    }
}
