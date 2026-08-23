package com.example.machinetest.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        int quantity,
        Instant createdAt,
        Instant updatedAt
) {
}