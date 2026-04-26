package com.orderpaymentsystem.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Kafka event consumed from 'payment-failure' topic. */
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
