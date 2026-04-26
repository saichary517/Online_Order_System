package com.orderpaymentsystem.paymentservice.service;

import com.orderpaymentsystem.paymentservice.dto.*;
import com.orderpaymentsystem.paymentservice.entity.Payment;
import com.orderpaymentsystem.paymentservice.kafka.PaymentEventProducer;
import com.orderpaymentsystem.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * PaymentService — The core payment processor.
 *
 * <p>
 * Design Decisions:
 * <ul>
 * <li>@Async: Payment processing does not block the Kafka consumer thread.
 * By annotating processPaymentAsync() with @Async, the Kafka listener
 * immediately returns, keeping Kafka throughput high.</li>
 * <li>Simulated payment: In production this calls a payment gateway (Stripe,
 * Razorpay).
 * We simulate a 90% success rate for demo purposes.</li>
 * <li>Kafka events: On result, we publish to payment-success or
 * payment-failure,
 * which the Notification Service reacts to.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer paymentEventProducer;

    /**
     * Processes payment asynchronously.
     * This method runs in a dedicated thread from the paymentExecutor pool.
     *
     * @param event the order event containing order and payment details
     */
    @Async("paymentExecutor")
    @Transactional
    public void processPaymentAsync(OrderCreatedEvent event) {
        log.info("🔄 Processing payment for orderId: {} on thread: {}",
                event.getOrderId(), Thread.currentThread().getName());

        // Check if payment already exists (idempotency — prevents duplicate processing)
        if (paymentRepository.existsByOrderId(event.getOrderId())) {
            log.warn("Payment already processed for orderId: {}. Skipping.", event.getOrderId());
            return;
        }

        // Create a PENDING payment record before processing
        Payment payment = Payment.builder()
                .orderId(event.getOrderId())
                .userId(event.getUserId())
                .amount(event.getAmount())
                .status(Payment.PaymentStatus.PENDING)
                .build();
        payment = paymentRepository.save(payment);

        // Simulate payment gateway call
        // 90% success rate for demo (random-based decision)
        boolean paymentSuccessful = simulatePaymentGateway(event);

        if (paymentSuccessful) {
            // Update payment status to SUCCESS
            payment.setStatus(Payment.PaymentStatus.SUCCESS);
            payment.setProcessedAt(LocalDateTime.now());
            paymentRepository.save(payment);

            log.info("✅ Payment SUCCESS for orderId: {} | paymentId: {}",
                    event.getOrderId(), payment.getId());

            // Publish payment-success Kafka event for Notification Service
            PaymentSuccessEvent successEvent = PaymentSuccessEvent.builder()
                    .orderId(event.getOrderId())
                    .userId(event.getUserId())
                    .paymentId(payment.getId())
                    .amount(event.getAmount())
                    .productName(event.getProductName())
                    .build();
            paymentEventProducer.publishPaymentSuccess(successEvent);

        } else {
            // Update payment status to FAILED
            String reason = "Payment declined by gateway — insufficient funds";
            payment.setStatus(Payment.PaymentStatus.FAILED);
            payment.setFailureReason(reason);
            payment.setProcessedAt(LocalDateTime.now());
            paymentRepository.save(payment);

            log.warn("❌ Payment FAILED for orderId: {} | reason: {}", event.getOrderId(), reason);

            // Publish payment-failure Kafka event for Notification Service
            PaymentFailureEvent failureEvent = PaymentFailureEvent.builder()
                    .orderId(event.getOrderId())
                    .userId(event.getUserId())
                    .reason(reason)
                    .productName(event.getProductName())
                    .build();
            paymentEventProducer.publishPaymentFailure(failureEvent);
        }
    }

    /**
     * Simulates external payment gateway call.
     * In production: call Stripe/Razorpay REST API here.
     *
     * @return true if payment approved, false if declined
     */
    private boolean simulatePaymentGateway(OrderCreatedEvent event) {
        try {
            // Simulate network delay for gateway call
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // 90% success rate simulation
        return Math.random() > 0.1;
    }

    /**
     * Retrieves payment by order ID.
     * Uses Optional for null safety.
     */
    @Transactional(readOnly = true)
    public Optional<PaymentResponse> getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .map(this::mapToResponse);
    }

    /**
     * Retrieves all payments sorted by amount descending.
     * Demonstrates Comparator + Lambda + Streams.
     */
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Payment::getAmount).reversed()) // Comparator + Lambda
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all payments for a specific user.
     */
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByUserId(Long userId) {
        return paymentRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .orderId(payment.getOrderId())
                .userId(payment.getUserId())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .failureReason(payment.getFailureReason())
                .processedAt(payment.getProcessedAt())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}
