package com.orderpaymentsystem.paymentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Payment Service Application Entry Point.
 *
 * <p>
 * Design Decisions:
 * <ul>
 * <li>Consumes 'order-created' Kafka events from Order Service.</li>
 * <li>Processes payment asynchronously using @Async and thread pools.</li>
 * <li>Publishes 'payment-success' or 'payment-failure' events to Notification
 * Service.</li>
 * <li>This design ensures Payment logic is isolated and independently
 * scalable.</li>
 * </ul>
 */
@SpringBootApplication
@EnableAsync
public class PaymentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
