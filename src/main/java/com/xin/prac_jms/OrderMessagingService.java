package com.xin.prac_jms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsClient;
import org.springframework.stereotype.Service;

@Service
public class OrderMessagingService {

    private static final Logger log = LoggerFactory.getLogger(OrderMessagingService.class);
    private final JmsClient jmsClient;

    public OrderMessagingService(JmsClient jmsClient){
        this.jmsClient = jmsClient;
    }

    public void sendSimplerOrder(Order order){
        log.info("Sending Order: {}", order);

        jmsClient.destination("order-queue")
                .send(order);
    }

    public void sendPriorityOrder(Order order){
        log.info("Sending priority order with QoS settings: {}", order.orderId());

        jmsClient
            .destination("order-queue")
            .withTimeToLive(300000) // 5 minutes TTL
            .withPriority(9) // highest priority
            .withDeliveryDelay(1000) // 1 second delay
            .send(order);
    }
}