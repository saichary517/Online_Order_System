package com.orderpaymentsystem.paymentservice.kafka;

import com.orderpaymentsystem.paymentservice.dto.PaymentFailureEvent;
import com.orderpaymentsystem.paymentservice.dto.PaymentSuccessEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka Producer for publishing payment result events.
 * Publishes to 'payment-success' or 'payment-failure' topics.
 * These are consumed by the Notification Service.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topic.payment-success}")
    private String paymentSuccessTopic;

    @Value("${kafka.topic.payment-failure}")
    private String paymentFailureTopic;

    /**
     * Publishes a payment-success event.
     *
     * @param event contains order, user, and payment details
     */
    public void publishPaymentSuccess(PaymentSuccessEvent event) {
        log.info("📤 Publishing payment-success event | orderId: {}", event.getOrderId());

        CompletableFuture<?> future = kafkaTemplate.send(
                paymentSuccessTopic, String.valueOf(event.getOrderId()), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("✅ payment-success published for orderId: {}", event.getOrderId());
            } else {
                log.error("❌ Failed to publish payment-success for orderId: {} | Error: {}",
                        event.getOrderId(), ex.getMessage());
            }
        });
    }

    /**
     * Publishes a payment-failure event.
     *
     * @param event contains order, user, and failure reason
     */
    public void publishPaymentFailure(PaymentFailureEvent event) {
        log.info("📤 Publishing payment-failure event | orderId: {} | reason: {}",
                event.getOrderId(), event.getReason());

        CompletableFuture<?> future = kafkaTemplate.send(
                paymentFailureTopic, String.valueOf(event.getOrderId()), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("✅ payment-failure published for orderId: {}", event.getOrderId());
            } else {
                log.error("❌ Failed to publish payment-failure for orderId: {} | Error: {}",
                        event.getOrderId(), ex.getMessage());
            }
        });
    }
}
