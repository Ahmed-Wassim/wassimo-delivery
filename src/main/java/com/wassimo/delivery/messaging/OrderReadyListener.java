package com.wassimo.delivery.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderReadyListener {

    private final DeliveryEventService deliveryEventService;

    public OrderReadyListener(DeliveryEventService deliveryEventService) {
        this.deliveryEventService = deliveryEventService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onOrderReady(OrderReadyEvent event) {
        deliveryEventService.handleOrderReady(event);
    }
}
