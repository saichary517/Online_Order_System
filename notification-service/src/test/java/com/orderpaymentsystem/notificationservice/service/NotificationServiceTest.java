package com.orderpaymentsystem.notificationservice.service;

import com.orderpaymentsystem.notificationservice.dto.PaymentFailureEvent;
import com.orderpaymentsystem.notificationservice.dto.PaymentSuccessEvent;
import com.orderpaymentsystem.notificationservice.entity.Notification;
import com.orderpaymentsystem.notificationservice.repository.NotificationRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for NotificationService.
 * Verifies that notifications are saved correctly for both success and failure
 * payment events.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationService Unit Tests")
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private PaymentSuccessEvent successEvent;
    private PaymentFailureEvent failureEvent;

    @BeforeEach
    void setUp() {
        successEvent = PaymentSuccessEvent.builder()
                .orderId(101L)
                .userId(10L)
                .paymentId(201L)
                .amount(new BigDecimal("1299.99"))
                .productName("Laptop")
                .build();

        failureEvent = PaymentFailureEvent.builder()
                .orderId(102L)
                .userId(10L)
                .reason("Insufficient funds")
                .productName("Phone")
                .build();
    }

    @Test
    @DisplayName("Should save EMAIL and SMS notifications when payment succeeds")
    void shouldSaveBothNotificationsOnPaymentSuccess() {
        // Arrange
        Notification savedNotification = Notification.builder()
                .id(1L)
                .userId(10L)
                .orderId(101L)
                .type(Notification.NotificationType.EMAIL)
                .status(Notification.NotificationStatus.SENT)
                .message("Payment success message")
                .createdAt(LocalDateTime.now())
                .build();

        when(notificationRepository.save(any(Notification.class))).thenReturn(savedNotification);

        // Act — directly calling the sync portion of what @Async wraps
        notificationService.sendSuccessNotificationsAsync(successEvent);

        // Assert — should save 2 notifications: EMAIL + SMS
        verify(notificationRepository, times(2)).save(any(Notification.class));
    }

    @Test
    @DisplayName("Should save EMAIL and SMS notifications when payment fails")
    void shouldSaveBothNotificationsOnPaymentFailure() {
        // Arrange
        Notification savedNotification = Notification.builder()
                .id(2L)
                .userId(10L)
                .orderId(102L)
                .type(Notification.NotificationType.EMAIL)
                .status(Notification.NotificationStatus.SENT)
                .message("Payment failure message")
                .createdAt(LocalDateTime.now())
                .build();

        when(notificationRepository.save(any(Notification.class))).thenReturn(savedNotification);

        // Act
        notificationService.sendFailureNotificationsAsync(failureEvent);

        // Assert
        verify(notificationRepository, times(2)).save(any(Notification.class));
    }

    @Test
    @DisplayName("Should return notifications for user sorted by date descending")
    void shouldReturnUserNotificationsSortedByDateDesc() {
        // Arrange
        Notification older = Notification.builder()
                .id(1L).userId(10L).orderId(101L)
                .type(Notification.NotificationType.EMAIL)
                .message("Older notification")
                .status(Notification.NotificationStatus.SENT)
                .createdAt(LocalDateTime.now().minusHours(2)).build();

        Notification newer = Notification.builder()
                .id(2L).userId(10L).orderId(101L)
                .type(Notification.NotificationType.SMS)
                .message("Newer notification")
                .status(Notification.NotificationStatus.SENT)
                .createdAt(LocalDateTime.now()).build();

        when(notificationRepository.findByUserId(10L)).thenReturn(Arrays.asList(older, newer));

        // Act
        List<Notification> notifications = notificationService.getNotificationsByUserId(10L);

        // Assert — newest first
        assertThat(notifications).hasSize(2);
        assertThat(notifications.get(0).getId()).isEqualTo(2L); // newer first
    }

    @Test
    @DisplayName("Should return notifications for a given order")
    void shouldReturnNotificationsForOrder() {
        // Arrange
        when(notificationRepository.findByOrderId(101L))
                .thenReturn(List.of(
                        Notification.builder().id(1L).userId(10L).orderId(101L)
                                .type(Notification.NotificationType.EMAIL)
                                .message("Success").status(Notification.NotificationStatus.SENT)
                                .createdAt(LocalDateTime.now()).build()
                ));

        // Act
        List<Notification> results = notificationService.getNotificationsByOrderId(101L);

        // Assert
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getOrderId()).isEqualTo(101L);
    }

    @Test
    @DisplayName("Should return empty list when no notifications for user")
    void shouldReturnEmptyListWhenNoNotifications() {
        when(notificationRepository.findByUserId(999L)).thenReturn(List.of());
        List<Notification> results = notificationService.getNotificationsByUserId(999L);
        assertThat(results).isEmpty();
    }
}
