package com.xin.prac_jms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class OrderReceiver {
    private static final Logger log = LoggerFactory.getLogger(OrderMessagingService.class);
    private static final String ORDER_QUEUE = "order-queue";

    @JmsListener(destination = ORDER_QUEUE)
    public void receiveOrder(Order order){
        log.info("Received Order: {}", order);
    }
}
