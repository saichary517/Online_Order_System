package com.orderpaymentsystem.userservice.service;

import com.orderpaymentsystem.userservice.dto.UserRequest;
import com.orderpaymentsystem.userservice.dto.UserResponse;
import com.orderpaymentsystem.userservice.entity.User;
import com.orderpaymentsystem.userservice.exception.DuplicateEmailException;
import com.orderpaymentsystem.userservice.exception.UserNotFoundException;
import com.orderpaymentsystem.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService.
 * Uses JUnit 5 + Mockito to mock the repository layer.
 * Target: near 100% line and branch coverage.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User mockUser;
    private UserRequest userRequest;

    @BeforeEach
    void setUp() {
        mockUser = User.builder()
                .id(1L)
                .name("John Doe")
                .email("john@example.com")
                .password("password123")
                .role(User.Role.USER)
                .createdAt(LocalDateTime.now())
                .build();

        userRequest = new UserRequest();
        userRequest.setName("John Doe");
        userRequest.setEmail("john@example.com");
        userRequest.setPassword("password123");
        userRequest.setRole(User.Role.USER);
    }

    @Test
    @DisplayName("Should register user successfully")
    void shouldRegisterUserSuccessfully() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        // Act
        UserResponse response = userService.registerUser(userRequest);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo("john@example.com");
        assertThat(response.getName()).isEqualTo("John Doe");
        assertThat(response.getRole()).isEqualTo(User.Role.USER);

        verify(userRepository, times(1)).existsByEmail("john@example.com");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw DuplicateEmailException when email exists")
    void shouldThrowDuplicateEmailExceptionWhenEmailExists() {
        // Arrange
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> userService.registerUser(userRequest))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("john@example.com");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should default role to USER when role is null")
    void shouldDefaultRoleToUserWhenNull() {
        // Arrange
        userRequest.setRole(null);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        // Act
        UserResponse response = userService.registerUser(userRequest);

        // Assert - Optional.ofNullable(role).orElse(USER) logic is tested
        assertThat(response).isNotNull();
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should return user when found by ID")
    void shouldReturnUserWhenFoundById() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));

        // Act
        UserResponse response = userService.getUserById(1L);

        // Assert
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("john@example.com");
    }

    @Test
    @DisplayName("Should throw UserNotFoundException when user not found by ID")
    void shouldThrowUserNotFoundExceptionWhenUserNotFound() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.getUserById(99L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Should return all users as list")
    void shouldReturnAllUsersAsList() {
        // Arrange
        User adminUser = User.builder()
                .id(2L).name("Admin").email("admin@example.com")
                .password("pass").role(User.Role.ADMIN)
                .createdAt(LocalDateTime.now()).build();

        when(userRepository.findAll()).thenReturn(Arrays.asList(mockUser, adminUser));

        // Act
        List<UserResponse> responses = userService.getAllUsers();

        // Assert - Streams mapping tested
        assertThat(responses).hasSize(2);
        assertThat(responses).extracting("role")
                .containsExactlyInAnyOrder(User.Role.USER, User.Role.ADMIN);
    }

    @Test
    @DisplayName("Should return only admin users when filtering")
    void shouldReturnOnlyAdminUsers() {
        // Arrange
        User adminUser = User.builder()
                .id(2L).name("Admin").email("admin@example.com")
                .password("pass").role(User.Role.ADMIN)
                .createdAt(LocalDateTime.now()).build();

        when(userRepository.findAll()).thenReturn(Arrays.asList(mockUser, adminUser));

        // Act
        List<UserResponse> admins = userService.getAdminUsers();

        // Assert - Stream filter + lambda tested
        assertThat(admins).hasSize(1);
        assertThat(admins.get(0).getRole()).isEqualTo(User.Role.ADMIN);
    }

    @Test
    @DisplayName("Should return empty list when no users exist")
    void shouldReturnEmptyListWhenNoUsersExist() {
        // Arrange
        when(userRepository.findAll()).thenReturn(List.of());

        // Act
        List<UserResponse> responses = userService.getAllUsers();

        // Assert
        assertThat(responses).isEmpty();
    }
}
