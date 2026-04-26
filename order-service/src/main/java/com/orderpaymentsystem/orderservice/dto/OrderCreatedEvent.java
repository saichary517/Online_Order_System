package com.orderpaymentsystem.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * Kafka event payload published to the 'order-created' topic.
 * Consumed by Payment Service to trigger payment processing.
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
