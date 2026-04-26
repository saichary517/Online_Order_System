package com.orderpaymentsystem.orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Order Service - Main application entry point.
 *
 * <p>
 * Design decisions:
 * <ul>
 * <li>@EnableAsync enables asynchronous parallel processing for order
 * validation.</li>
 * <li>Orders trigger Kafka events consumed by the Payment Service.</li>
 * </ul>
 */
@SpringBootApplication
@EnableAsync
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
