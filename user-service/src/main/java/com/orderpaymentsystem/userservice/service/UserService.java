package com.orderpaymentsystem.userservice.service;

import com.orderpaymentsystem.userservice.dto.UserRequest;
import com.orderpaymentsystem.userservice.dto.UserResponse;
import com.orderpaymentsystem.userservice.entity.User;
import com.orderpaymentsystem.userservice.exception.DuplicateEmailException;
import com.orderpaymentsystem.userservice.exception.UserNotFoundException;
import com.orderpaymentsystem.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * UserService handles all business logic for user management.
 *
 * <p>
 * Design Decisions:
 * <ul>
 * <li>Uses Java 8 Streams to map entity lists to DTOs efficiently.</li>
 * <li>Uses Optional to avoid NullPointerException on optional lookups.</li>
 * <li>Password should be hashed in production (BCrypt) — kept plain here for
 * clarity.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    /**
     * Registers a new user after validating email uniqueness.
     *
     * @param request the user registration details
     * @return the created user as a response DTO
     * @throws DuplicateEmailException if email is already in use
     */
    @Transactional
    public UserResponse registerUser(UserRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());

        // Check for duplicate email using Optional
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed — email already exists: {}", request.getEmail());
            throw new DuplicateEmailException(request.getEmail());
        }

        // Build user entity from DTO (DTO ↔ Entity mapping)
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(request.getPassword()) // NOTE: Use BCrypt in production
                .role(Optional.ofNullable(request.getRole()).orElse(User.Role.USER))
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully with id: {}", savedUser.getId());
        return mapToResponse(savedUser);
    }

    /**
     * Retrieves a user by ID.
     *
     * @param id the user ID
     * @return the user as a response DTO
     * @throws UserNotFoundException if user does not exist
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        log.debug("Fetching user with id: {}", id);
        // Optional used to gracefully handle missing user
        return userRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    /**
     * Retrieves all registered users.
     * Uses Java 8 Streams to map entity list to DTO list.
     *
     * @return list of all users as response DTOs
     */
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        log.debug("Fetching all users");
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse) // Lambda: entity → DTO mapping
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all users with role ADMIN.
     * Demonstrates Streams + Lambdas for role-based filtering.
     *
     * @return list of admin users
     */
    @Transactional(readOnly = true)
    public List<UserResponse> getAdminUsers() {
        log.debug("Fetching all ADMIN users");
        // Using Streams to filter by role (demonstrates Java 8 stream + lambda)
        return userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == User.Role.ADMIN)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Maps a User entity to a UserResponse DTO.
     * Centralized mapping method (Single Responsibility).
     *
     * @param user the entity
     * @return the response DTO
     */
    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
