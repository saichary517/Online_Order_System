package com.orderpaymentsystem.paymentservice.controller;

import com.orderpaymentsystem.paymentservice.dto.PaymentResponse;
import com.orderpaymentsystem.paymentservice.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Payment inquiry endpoints.
 * Payments are created automatically via Kafka event consumption.
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Payment Management", description = "APIs for querying payment status")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get payment by order ID", description = "Returns payment status for a given order")
    public ResponseEntity<PaymentResponse> getPaymentByOrderId(@PathVariable Long orderId) {
        log.info("GET /api/payments/order/{}", orderId);
        return paymentService.getPaymentByOrderId(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Get all payments", description = "Returns all payments sorted by amount descending")
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        log.info("GET /api/payments");
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get payments by user ID")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByUser(@PathVariable Long userId) {
        log.info("GET /api/payments/user/{}", userId);
        return ResponseEntity.ok(paymentService.getPaymentsByUserId(userId));
    }
}
