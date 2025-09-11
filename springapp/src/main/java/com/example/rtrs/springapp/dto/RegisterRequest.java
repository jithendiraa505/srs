package com.example.rtrs.springapp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import com.example.rtrs.springapp.model.User; // for User.Role

@Data
public class RegisterRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is required")
    private String email;

    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;

    /**
     * Optional. If null, AuthService.register(...) should default to User.Role.CUSTOMER.
     * Be careful: allowing clients to set this can lead to privilege escalation unless you
     * validate/override it on the server (recommended).
     */
    private User.Role role;
}
