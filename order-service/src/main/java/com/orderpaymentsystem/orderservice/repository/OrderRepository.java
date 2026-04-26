package com.orderpaymentsystem.orderservice.repository;

import com.orderpaymentsystem.orderservice.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA Repository for Order entity.
 * Includes custom JPQL and native queries.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Find all orders belonging to a specific user.
     */
    List<Order> findByUserId(Long userId);

    /**
     * Find orders by status (e.g., all PENDING orders for processing).
     */
    List<Order> findByStatus(Order.OrderStatus status);

    /**
     * Native SQL query: Join query demonstrating enterprise-grade SQL.
     * In production the Payment DB join is done at API Gateway level;
     * this query is for same-DB scenario or reporting.
     */
    @Query(value = "SELECT * FROM orders WHERE user_id = :userId AND status = :status", nativeQuery = true)
    List<Order> findByUserIdAndStatusNative(
            @Param("userId") Long userId,
            @Param("status") String status);

    /**
     * Count orders by user ID (used for dashboard stats).
     */
    long countByUserId(Long userId);
}
