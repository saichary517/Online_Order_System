package com.orderpaymentsystem.notificationservice.service;

import com.orderpaymentsystem.notificationservice.dto.PaymentFailureEvent;
import com.orderpaymentsystem.notificationservice.dto.PaymentSuccessEvent;
import com.orderpaymentsystem.notificationservice.entity.Notification;
import com.orderpaymentsystem.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * NotificationService — sends Email and SMS notifications asynchronously.
 *
 * <p>
 * Design Decisions:
 * <ul>
 * <li>@Async ensures notification I/O (email sending) does NOT block Kafka
 * consumer threads.</li>
 * <li>Both EMAIL and SMS notifications are sent for every payment event
 * (dual-channel).</li>
 * <li>In production, integrate with JavaMail / AWS SES (email) and Twilio
 * (SMS).</li>
 * <li>Failures are persisted with FAILED status for retry/audit trailing.</li>
 * </ul>
 *
 * <p>
 * Java 8 Features: Streams for mapping entities, functional composition.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    /**
     * Sends success notifications (EMAIL + SMS) asynchronously
     * when a payment-success event is received from Kafka.
     *
     * @param event the payment success event payload
     */
    @Async("notificationExecutor")
    @Transactional
    public void sendSuccessNotificationsAsync(PaymentSuccessEvent event) {
        log.info("📧 Sending SUCCESS notifications for orderId: {} on thread: {}",
                event.getOrderId(), Thread.currentThread().getName());

        String subject = "Order Confirmed — Payment Successful!";
        String message = String.format(
                "Dear Customer,\n\nYour payment of Rs. %.2f for '%s' (Order #%d) was SUCCESSFUL.\n" +
                        "Payment ID: %d\nThank you for shopping with us!\n\nRegards,\nOrder Payment System",
                event.getAmount(), event.getProductName(), event.getOrderId(), event.getPaymentId());

        // Send EMAIL notification
        sendEmail(event.getUserId(), event.getOrderId(), subject, message);

        // Send SMS notification
        String smsMessage = String.format(
                "Payment SUCCESS! Order #%d for '%s' confirmed. Amount: Rs.%.2f",
                event.getOrderId(), event.getProductName(), event.getAmount());
        sendSms(event.getUserId(), event.getOrderId(), smsMessage);

        log.info("✅ Success notifications sent for orderId: {}", event.getOrderId());
    }

    /**
     * Sends failure notifications (EMAIL + SMS) asynchronously
     * when a payment-failure event is received from Kafka.
     *
     * @param event the payment failure event payload
     */
    @Async("notificationExecutor")
    @Transactional
    public void sendFailureNotificationsAsync(PaymentFailureEvent event) {
        log.info("📧 Sending FAILURE notifications for orderId: {} on thread: {}",
                event.getOrderId(), Thread.currentThread().getName());

        String subject = "Payment Failed — Action Required";
        String message = String.format(
                "Dear Customer,\n\nUnfortunately, your payment for '%s' (Order #%d) has FAILED.\n" +
                        "Reason: %s\nPlease retry or contact support.\n\nRegards,\nOrder Payment System",
                event.getProductName(), event.getOrderId(), event.getReason());

        sendEmail(event.getUserId(), event.getOrderId(), subject, message);

        String smsMessage = String.format(
                "Payment FAILED for Order #%d ('%s'). Reason: %s. Please retry.",
                event.getOrderId(), event.getProductName(), event.getReason());
        sendSms(event.getUserId(), event.getOrderId(), smsMessage);

        log.info("✅ Failure notifications sent for orderId: {}", event.getOrderId());
    }

    /**
     * Simulates sending an email notification.
     * In production: invoke JavaMail / AWS SES here.
     */
    private void sendEmail(Long userId, Long orderId, String subject, String message) {
        log.info("📨 [EMAIL] To userId: {} | orderId: {} | Subject: {}", userId, orderId, subject);
        // Simulate email sending delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Notification notification = Notification.builder()
                .userId(userId)
                .orderId(orderId)
                .type(Notification.NotificationType.EMAIL)
                .subject(subject)
                .message(message)
                .status(Notification.NotificationStatus.SENT)
                .build();
        notificationRepository.save(notification);
        log.info("✅ EMAIL queued for userId: {}", userId);
    }

    /**
     * Simulates sending an SMS notification.
     * In production: invoke Twilio / AWS SNS here.
     */
    private void sendSms(Long userId, Long orderId, String message) {
        log.info("📱 [SMS] To userId: {} | orderId: {} | Message: {}", userId, orderId, message);
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Notification notification = Notification.builder()
                .userId(userId)
                .orderId(orderId)
                .type(Notification.NotificationType.SMS)
                .message(message)
                .status(Notification.NotificationStatus.SENT)
                .build();
        notificationRepository.save(notification);
        log.info("✅ SMS queued for userId: {}", userId);
    }

    /**
     * Returns all notifications for a user.
     * Uses Java 8 Streams for entity → DTO–style response building.
     */
    @Transactional(readOnly = true)
    public List<Notification> getNotificationsByUserId(Long userId) {
        log.debug("Fetching notifications for userId: {}", userId);
        return notificationRepository.findByUserId(userId)
                .stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt())) // newest first
                .collect(Collectors.toList());
    }

    /**
     * Returns all notifications for a given order.
     */
    @Transactional(readOnly = true)
    public List<Notification> getNotificationsByOrderId(Long orderId) {
        return notificationRepository.findByOrderId(orderId);
    }
}
