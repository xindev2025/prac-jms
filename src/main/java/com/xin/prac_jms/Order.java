package com.xin.prac_jms;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Order(
    String orderId,
    String customerId,
    BigDecimal amount,
    OrderStatus orderStatus,
    LocalDateTime timestamp
) {
    public enum OrderStatus{
        PENDING, PROCESSING, COMPLETED, FAILED
    }
}