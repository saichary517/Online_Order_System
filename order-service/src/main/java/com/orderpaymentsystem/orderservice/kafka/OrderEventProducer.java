package com.orderpaymentsystem.orderservice.kafka;

import com.orderpaymentsystem.orderservice.dto.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka Producer for publishing 'order-created' events.
 *
 * <p>
 * Why Kafka?
 * Kafka decouples the Order Service from Payment Service.
 * The Order Service doesn't need to know how or when payment is processed —
 * it simply publishes a message and continues, achieving async processing.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventProducer {

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    @Value("${kafka.topic.order-created}")
    private String orderCreatedTopic;

    /**
     * Publishes an order-created event to Kafka.
     * Uses the orderId as the Kafka message key to guarantee ordering per order.
     *
     * @param event the order event payload
     */
    public void publishOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("Publishing order-created event for orderId: {} to topic: {}",
                event.getOrderId(), orderCreatedTopic);

        // Kafka send returns CompletableFuture - non-blocking
        CompletableFuture<SendResult<String, OrderCreatedEvent>> future = kafkaTemplate.send(orderCreatedTopic,
                String.valueOf(event.getOrderId()), event);

        // Async callback: log success or failure without blocking
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Order event published successfully | orderId: {} | partition: {} | offset: {}",
                        event.getOrderId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to publish order event for orderId: {} | Error: {}",
                        event.getOrderId(), ex.getMessage(), ex);
            }
        });
    }
}
