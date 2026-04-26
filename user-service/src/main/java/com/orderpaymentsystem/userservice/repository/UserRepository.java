package com.orderpaymentsystem.userservice.repository;

import com.orderpaymentsystem.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for User entity.
 * Provides CRUD operations and custom query methods.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by email address (used for login and duplicate check).
     */
    Optional<User> findByEmail(String email);

    /**
     * Find all users by role (used for admin operations).
     */
    List<User> findByRole(User.Role role);

    /**
     * Check if email already exists in the database.
     */
    boolean existsByEmail(String email);
}
