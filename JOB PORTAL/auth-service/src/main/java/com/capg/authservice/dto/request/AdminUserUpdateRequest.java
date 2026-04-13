package com.capg.authservice.dto.request;
//package com.capg.authservice.dto.request;

import com.capg.authservice.enums.UserRole;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO representing an administrative request to update any user's data.
 */
@Data
public class AdminUserUpdateRequest {

    @Size(max = 100, message = "Name cannot be longer than 100 characters")
    private String name;

    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@gmail\\.com$", message = "Only @gmail.com email addresses are allowed")
    private String email;

    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
    private String phone;

    private UserRole role;
}
