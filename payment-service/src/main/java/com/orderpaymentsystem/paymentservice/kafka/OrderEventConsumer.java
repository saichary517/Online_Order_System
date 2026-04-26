package com.orderpaymentsystem.paymentservice.kafka;

import com.orderpaymentsystem.paymentservice.dto.OrderCreatedEvent;
import com.orderpaymentsystem.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka Consumer for the 'order-created' topic.
 *
 * <p>
 * Why Kafka Listener?
 * The Payment Service does not poll or call the Order Service.
 * Instead, it reacts to events — this is the hallmark of Event-Driven
 * Architecture.
 * Decoupling order creation from payment processing allows each service to
 * scale independently.
 *
 * <p>
 * Each Kafka message is a JSON-serialized OrderCreatedEvent.
 * This consumer hands off processing to PaymentService's @Async method.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final PaymentService paymentService;

    /**
     * Listens to the 'order-created' Kafka topic.
     * Triggers asynchronous payment processing for each order event.
     *
     * @param event the order event payload from Order Service
     */
    @KafkaListener(topics = "${kafka.topic.order-created}", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "kafkaListenerContainerFactory")
    public void consumeOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("📨 Received order-created event | orderId: {} | userId: {} | amount: {}",
                event.getOrderId(), event.getUserId(), event.getAmount());

        // Delegate to async payment processing
        // This method is annotated @Async so it immediately returns,
        // and the Kafka consumer thread is freed to process the next message
        paymentService.processPaymentAsync(event);

        log.info("Payment processing triggered asynchronously for orderId: {}", event.getOrderId());
    }
}
