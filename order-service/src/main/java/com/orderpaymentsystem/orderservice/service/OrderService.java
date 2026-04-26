package com.orderpaymentsystem.orderservice.service;

import com.orderpaymentsystem.orderservice.dto.OrderCreatedEvent;
import com.orderpaymentsystem.orderservice.dto.OrderRequest;
import com.orderpaymentsystem.orderservice.dto.OrderResponse;
import com.orderpaymentsystem.orderservice.entity.Order;
import com.orderpaymentsystem.orderservice.exception.OrderNotFoundException;
import com.orderpaymentsystem.orderservice.kafka.OrderEventProducer;
import com.orderpaymentsystem.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * OrderService handles order creation, retrieval, and Kafka event publishing.
 *
 * <p>
 * Java 8 Features Used:
 * <ul>
 * <li>Streams & Lambdas: mapping/filtering order lists</li>
 * <li>Comparator: sorting orders by amount</li>
 * <li>Optional: safe null handling</li>
 * <li>CompletableFuture: parallel async validation</li>
 * </ul>
 *
 * <p>
 * Async Design:
 * Stock and user validation run in parallel using @Async +
 * CompletableFuture.allOf().
 * Once validations pass, the order is saved and a Kafka event is published.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    /**
     * Creates a new order and publishes an order-created Kafka event.
     * Validation steps (stock, user) run in parallel threads using @Async.
     *
     * @param request the order creation details
     * @return the created order as DTO
     */
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating order for userId: {}, product: {}", request.getUserId(), request.getProductName());

        // Run validations concurrently using CompletableFuture
        // This demonstrates parallel async processing (ExecutorService pattern)
        CompletableFuture<Boolean> stockValidation = validateStock(request.getProductName(), request.getQuantity());
        CompletableFuture<Boolean> userValidation = validateUser(request.getUserId());

        // Wait for both validations to complete before proceeding
        CompletableFuture.allOf(stockValidation, userValidation).join();
        log.info("Parallel validation completed for order | user: {}", request.getUserId());

        // Build and save the Order entity (DTO → Entity mapping)
        Order order = Order.builder()
                .userId(request.getUserId())
                .productName(request.getProductName())
                .quantity(request.getQuantity())
                .amount(request.getAmount())
                .status(Order.OrderStatus.PENDING)
                .build();

        Order savedOrder = orderRepository.save(order);
        log.info("Order saved with id: {}", savedOrder.getId());

        // Publish Kafka event: Payment Service will consume this asynchronously
        // This decouples order creation from payment processing
        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(savedOrder.getId())
                .userId(savedOrder.getUserId())
                .productName(savedOrder.getProductName())
                .quantity(savedOrder.getQuantity())
                .amount(savedOrder.getAmount())
                .build();

        orderEventProducer.publishOrderCreatedEvent(event);
        return mapToResponse(savedOrder);
    }

    /**
     * Validates stock availability asynchronously.
     * In production, this would call an inventory service.
     * 
     * @Async runs this in a separate thread (orderValidationExecutor pool)
     */
    @Async("orderValidationExecutor")
    public CompletableFuture<Boolean> validateStock(String product, int quantity) {
        log.debug("Validating stock for product: {} qty: {} on thread: {}",
                product, quantity, Thread.currentThread().getName());
        // Simulate external inventory check
        return CompletableFuture.completedFuture(true);
    }

    /**
     * Validates user existence asynchronously.
     * In production, this would call the User Service via REST or messaging.
     */
    @Async("orderValidationExecutor")
    public CompletableFuture<Boolean> validateUser(Long userId) {
        log.debug("Validating user: {} on thread: {}", userId, Thread.currentThread().getName());
        // Simulate user service call
        return CompletableFuture.completedFuture(true);
    }

    /**
     * Retrieves an order by its ID.
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        log.debug("Fetching order with id: {}", id);
        return orderRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    /**
     * Returns all orders sorted by amount descending.
     * Demonstrates Comparator + Lambda + Streams.
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        log.debug("Fetching all orders");
        return orderRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Order::getAmount).reversed()) // Lambda + Comparator
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Returns all orders for a specific user, sorted by creation date.
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        log.debug("Fetching orders for userId: {}", userId);
        return orderRepository.findByUserId(userId)
                .stream()
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Updates an order's status (called internally by Kafka consumer if
     * co-located).
     */
    @Transactional
    public void updateOrderStatus(Long orderId, Order.OrderStatus newStatus) {
        log.info("Updating order {} status to {}", orderId, newStatus);
        orderRepository.findById(orderId).ifPresent(order -> {
            order.setStatus(newStatus);
            orderRepository.save(order);
        });
    }

    /**
     * Entity → DTO mapping.
     */
    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .productName(order.getProductName())
                .quantity(order.getQuantity())
                .amount(order.getAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
