package com.orderpaymentsystem.userservice.controller;

import com.orderpaymentsystem.userservice.dto.UserRequest;
import com.orderpaymentsystem.userservice.dto.UserResponse;
import com.orderpaymentsystem.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for User management operations.
 * Exposes endpoints for registration, retrieval, and admin operations.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Management", description = "APIs for user registration and retrieval")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    /**
     * Register a new user.
     *
     * @param request user registration details
     * @return the created user with 201 status
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account with USER or ADMIN role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "409", description = "Email already registered")
    })
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody UserRequest request) {
        log.info("POST /api/users/register - email: {}", request.getEmail());
        UserResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieve a user by their ID.
     *
     * @param id the user's database ID
     * @return user details
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieves a user's details by their unique ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<UserResponse> getUserById(
            @Parameter(description = "User ID", required = true) @PathVariable Long id) {
        log.info("GET /api/users/{}", id);
        return ResponseEntity.ok(userService.getUserById(id));
    }

    /**
     * Retrieve all registered users.
     *
     * @return list of all users
     */
    @GetMapping
    @Operation(summary = "Get all users", description = "Returns a list of all registered users")
    @ApiResponse(responseCode = "200", description = "Users retrieved successfully")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        log.info("GET /api/users - fetching all users");
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * Retrieve all admin users.
     * Uses Stream filtering in the service layer.
     *
     * @return list of admin users
     */
    @GetMapping("/admins")
    @Operation(summary = "Get all admin users", description = "Returns a list of all users with ADMIN role")
    public ResponseEntity<List<UserResponse>> getAdminUsers() {
        log.info("GET /api/users/admins");
        return ResponseEntity.ok(userService.getAdminUsers());
    }
}
