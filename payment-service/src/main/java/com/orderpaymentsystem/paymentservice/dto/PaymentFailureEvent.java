package com.orderpaymentsystem.paymentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Kafka event payload for 'payment-failure' topic.
 * Consumed by Notification Service to send failure notifications.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentFailureEvent {
    private Long orderId;
    private Long userId;
    private String reason;
    private String productName;
}
