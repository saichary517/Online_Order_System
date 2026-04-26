package com.orderpaymentsystem.notificationservice.kafka;

import com.orderpaymentsystem.notificationservice.dto.PaymentFailureEvent;
import com.orderpaymentsystem.notificationservice.dto.PaymentSuccessEvent;
import com.orderpaymentsystem.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka Consumer for payment result events.
 *
 * <p>
 * Listens to:
 * <ul>
 * <li>'payment-success' — triggers success email/SMS</li>
 * <li>'payment-failure' — triggers failure email/SMS</li>
 * </ul>
 *
 * <p>
 * Notification Service is the FINAL step in the event chain.
 * It completes the asynchronous pipeline:
 * Order → Payment → Notification
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

    private final NotificationService notificationService;

    /**
     * Consumes payment-success events and triggers success notifications.
     */
    @KafkaListener(topics = "${kafka.topic.payment-success}", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "kafkaListenerContainerFactory")
    public void consumePaymentSuccess(PaymentSuccessEvent event) {
        log.info("📨 Received payment-success event | orderId: {} | userId: {}",
                event.getOrderId(), event.getUserId());
        // Hand off to async notification service so consumer thread is freed
        // immediately
        notificationService.sendSuccessNotificationsAsync(event);
    }

    /**
     * Consumes payment-failure events and triggers failure notifications.
     */
    @KafkaListener(topics = "${kafka.topic.payment-failure}", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "kafkaListenerContainerFactory")
    public void consumePaymentFailure(PaymentFailureEvent event) {
        log.info("📨 Received payment-failure event | orderId: {} | userId: {} | reason: {}",
                event.getOrderId(), event.getUserId(), event.getReason());
        notificationService.sendFailureNotificationsAsync(event);
    }
}
