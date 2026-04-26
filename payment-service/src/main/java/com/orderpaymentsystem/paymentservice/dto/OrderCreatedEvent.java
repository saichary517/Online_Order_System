package com.orderpaymentsystem.paymentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * Kafka event payload received from the 'order-created' topic.
 * Published by Order Service, consumed by Payment Service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent {
    private Long orderId;
    private Long userId;
    private String productName;
    private Integer quantity;
    private BigDecimal amount;
}
