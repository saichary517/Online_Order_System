package com.orderpaymentsystem.paymentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * Kafka event payload for 'payment-success' topic.
 * Consumed by Notification Service to send success emails/SMS.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentSuccessEvent {
    private Long orderId;
    private Long userId;
    private Long paymentId;
    private BigDecimal amount;
    private String productName;
}
