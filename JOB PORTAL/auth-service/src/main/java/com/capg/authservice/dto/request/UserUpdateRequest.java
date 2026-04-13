package com.capg.authservice.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO representing a user's request to update their own profile information.
 */
@Data
public class UserUpdateRequest {

    @Size(max = 100, message = "Name cannot be longer than 100 characters")
    private String name;

    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@gmail\\.com$", message = "Only @gmail.com email addresses are allowed")
    private String email;

    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private String currentPassword;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
    private String phone;
}
