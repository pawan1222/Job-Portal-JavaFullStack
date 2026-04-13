package com.capg.authservice.dto.response;

import com.capg.authservice.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO containing user information and a security token returned after successful login or registration.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {

    private Long id;
    private String token;
    private String name;
    private String email;
    private String phone;
    private UserRole role;
    private String message;
    private LocalDateTime createdAt;
}