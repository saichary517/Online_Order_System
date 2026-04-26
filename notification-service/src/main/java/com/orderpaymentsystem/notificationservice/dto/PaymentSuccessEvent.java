package com.orderpaymentsystem.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/** Kafka event consumed from 'payment-success' topic. */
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
