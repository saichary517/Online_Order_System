package com.orderpaymentsystem.orderservice.service;

import com.orderpaymentsystem.orderservice.dto.OrderRequest;
import com.orderpaymentsystem.orderservice.dto.OrderResponse;
import com.orderpaymentsystem.orderservice.entity.Order;
import com.orderpaymentsystem.orderservice.exception.OrderNotFoundException;
import com.orderpaymentsystem.orderservice.kafka.OrderEventProducer;
import com.orderpaymentsystem.orderservice.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for OrderService.
 * Mocks repository and Kafka producer for pure logic testing.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderEventProducer orderEventProducer;

    @InjectMocks
    private OrderService orderService;

    private Order mockOrder;
    private OrderRequest orderRequest;

    @BeforeEach
    void setUp() {
        mockOrder = Order.builder()
                .id(1L)
                .userId(10L)
                .productName("Laptop")
                .quantity(1)
                .amount(new BigDecimal("1299.99"))
                .status(Order.OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        orderRequest = new OrderRequest();
        orderRequest.setUserId(10L);
        orderRequest.setProductName("Laptop");
        orderRequest.setQuantity(1);
        orderRequest.setAmount(new BigDecimal("1299.99"));
    }

    @Test
    @DisplayName("Should create order and publish Kafka event")
    void shouldCreateOrderAndPublishKafkaEvent() {
        // Arrange
        when(orderRepository.save(any(Order.class))).thenReturn(mockOrder);
        doNothing().when(orderEventProducer).publishOrderCreatedEvent(any());

        // Act
        OrderResponse response = orderService.createOrder(orderRequest);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getProductName()).isEqualTo("Laptop");
        assertThat(response.getStatus()).isEqualTo(Order.OrderStatus.PENDING);

        verify(orderRepository, times(1)).save(any(Order.class));
        verify(orderEventProducer, times(1)).publishOrderCreatedEvent(any());
    }

    @Test
    @DisplayName("Should return order when found by ID")
    void shouldReturnOrderWhenFoundById() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(mockOrder));

        // Act
        OrderResponse response = orderService.getOrderById(1L);

        // Assert
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getProductName()).isEqualTo("Laptop");
    }

    @Test
    @DisplayName("Should throw OrderNotFoundException when order not found")
    void shouldThrowOrderNotFoundExceptionWhenNotFound() {
        // Arrange
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> orderService.getOrderById(99L))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Should return all orders sorted by amount descending")
    void shouldReturnAllOrdersSortedByAmount() {
        // Arrange - two orders with different amounts
        Order cheapOrder = Order.builder().id(2L).userId(10L)
                .productName("Keyboard").quantity(1).amount(new BigDecimal("49.99"))
                .status(Order.OrderStatus.PENDING)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();

        when(orderRepository.findAll()).thenReturn(Arrays.asList(cheapOrder, mockOrder));

        // Act
        List<OrderResponse> orders = orderService.getAllOrders();

        // Assert - Laptop (1299.99) should come first (descending sort)
        assertThat(orders).hasSize(2);
        assertThat(orders.get(0).getAmount()).isGreaterThan(orders.get(1).getAmount());
        assertThat(orders.get(0).getProductName()).isEqualTo("Laptop");
    }

    @Test
    @DisplayName("Should return orders filtered by user ID")
    void shouldReturnOrdersForSpecificUser() {
        // Arrange
        when(orderRepository.findByUserId(10L)).thenReturn(List.of(mockOrder));

        // Act
        List<OrderResponse> orders = orderService.getOrdersByUserId(10L);

        // Assert
        assertThat(orders).hasSize(1);
        assertThat(orders.get(0).getUserId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("Should update order status")
    void shouldUpdateOrderStatus() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(mockOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(mockOrder);

        // Act
        orderService.updateOrderStatus(1L, Order.OrderStatus.CONFIRMED);

        // Assert
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    @DisplayName("Should not fail when updating non-existent order status")
    void shouldNotFailWhenUpdatingNonExistentOrder() {
        // Arrange
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        // Act - should complete without exception (ifPresent pattern)
        assertThatNoException().isThrownBy(() -> orderService.updateOrderStatus(999L, Order.OrderStatus.CONFIRMED));
    }
}
