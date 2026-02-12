package com.xin.prac_jms;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties.Apiversion.Use;
import org.springframework.jms.core.JmsClient;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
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

    // Send with Custom Headers
    public void sendOrderWithMetadata(Order order, Map<String, Object> metadata){
        log.info("Sending Order with metadata: {}", order);

        Message<Order> message = MessageBuilder
            .withPayload(order)
            .setHeader("source", "web-portal")
            .setHeader("region", metadata.get("region"))
            .setHeader("processedBy", "jms-client-demo")
            .build();


        jmsClient
            .destination("order-queue")
            .withTimeToLive(60000)
            .send(message);
    }

    // Receive and Convert (Type-Safe Retrieval)
    public Optional<Order> receiveAndConvert(){
        log.info("Receiving and converting order");
        
        return jmsClient
            .destination("order-queue")
            .withReceiveTimeout(3000)
            .receive(Order.class);
    }


     // Use Case: Scenarios requiring immediate confirmation or processed result, such as
     // order validation, payment processing, or any operation where you need to wait for
     // and act on the response. Note: This blocks the calling thread - use async patterns
     // for high-throughput scenarios.
     public Order processOrderSynchronously(Order order){
        log.info("Processing order synchronously: {}", order.orderId());

        Message<Order> request = MessageBuilder
            .withPayload(order)
            .setHeader("operation", "process")
            .build();
        
        // block pattern
        Optional<Message<?>> reply = jmsClient
            .destination("order-processor")
            .withReceiveTimeout(10000)
            .sendAndReceive(request);
        
        // async pattern
        // We send the message and move on immediately
        // return CompletableFuture.runAsync(() -> {
        //     jmsClient.destination("order-processor").send(request);
        // });

        return reply 
            .map(msg -> (Order) msg.getPayload())
            .orElseThrow(() -> new RuntimeException("No reply received"));
     }
}   