package com.example.machinetest.dto;

import java.util.UUID;

public record LoginResponse(
        String message,
        String token,
        String tokenType,
        long expiresIn,
        UserSummary user
) {
    public record UserSummary(UUID id, String username, String email, String userType) {
    }
}