package com.orderpaymentsystem.notificationservice.controller;

import com.orderpaymentsystem.notificationservice.entity.Notification;
import com.orderpaymentsystem.notificationservice.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for querying sent notification records.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notification Management", description = "APIs for querying email/SMS notification records")
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get notifications by user ID", description = "Returns all email and SMS notifications sent to a user, newest first")
    public ResponseEntity<List<Notification>> getNotificationsByUser(@PathVariable Long userId) {
        log.info("GET /api/notifications/user/{}", userId);
        return ResponseEntity.ok(notificationService.getNotificationsByUserId(userId));
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get notifications by order ID")
    public ResponseEntity<List<Notification>> getNotificationsByOrder(@PathVariable Long orderId) {
        log.info("GET /api/notifications/order/{}", orderId);
        return ResponseEntity.ok(notificationService.getNotificationsByOrderId(orderId));
    }
}
