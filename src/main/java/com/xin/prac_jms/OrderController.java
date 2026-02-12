package com.xin.prac_jms;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final static Logger log = LoggerFactory.getLogger(OrderController.class);
    private final OrderMessagingService orderMessagingService;

    public OrderController(OrderMessagingService orderMessagingService){
        this.orderMessagingService = orderMessagingService;
    }

    @PostMapping("/simple")
    public ResponseEntity<String> sendSimpleOrder(@RequestBody Order order){
        orderMessagingService.sendSimplerOrder(order);
        return ResponseEntity.ok("Order send: " + order.orderId());
    }

    @PostMapping("/priority")
    public ResponseEntity<String> sendPriorityOrder(@RequestBody Order order){
        orderMessagingService.sendPriorityOrder(order);
        return ResponseEntity.ok("Order priority order with QoS settings: " + order.orderId());
    }

    @PostMapping("/with-metadata")
    public ResponseEntity<String> sendWithMetadata(@RequestBody Order order, @RequestParam String region){
        Map<String, Object> metadata = Map.of("region", region);
        orderMessagingService.sendOrderWithMetadata(order, metadata);
        return ResponseEntity.ok("Order send with metadata: " + order.orderId());
    }

    @PostMapping("/process")
    public ResponseEntity<Order> processOrder(@RequestBody Order order){
        Order processed = orderMessagingService.processOrderSynchronously(order);
        return ResponseEntity.ok(processed);
    }

    
}
