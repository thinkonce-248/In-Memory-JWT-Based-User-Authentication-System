package com.example.machinetest.dto;

import java.util.UUID;

public record SignupResponse(String message, UUID userId) {
}