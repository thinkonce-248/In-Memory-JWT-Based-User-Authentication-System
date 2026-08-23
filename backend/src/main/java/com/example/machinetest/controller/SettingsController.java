package com.example.machinetest.controller;

import com.example.machinetest.dto.SettingsResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/settings")
@SecurityRequirement(name = "bearerAuth")
public class SettingsController {

    @GetMapping
    public ResponseEntity<SettingsResponse> settings() {
        return ResponseEntity.ok(new SettingsResponse("Welcome to Settings", "ADMINISTRATOR"));
    }
}