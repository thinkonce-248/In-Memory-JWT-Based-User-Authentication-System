package com.example.machinetest.dto;

import com.example.machinetest.entity.UserType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 8, max = 50, message = "Username must be between 8 and 50 characters")
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Pattern(regexp = "^(?=.*@)(?=.*_).+$", message = "Email must contain @ and _")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 12, message = "Password must be between 8 and 12 characters")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).+$",
                message = "Password must contain uppercase, lowercase, number, and special character"
        )
        String password,

        @NotNull(message = "User type is required")
        UserType userType
) {
}