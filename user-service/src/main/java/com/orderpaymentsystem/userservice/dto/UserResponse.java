package com.orderpaymentsystem.userservice.dto;

import com.orderpaymentsystem.userservice.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * DTO for User API response.
 * Password is intentionally excluded for security.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private User.Role role;
    private LocalDateTime createdAt;
}
