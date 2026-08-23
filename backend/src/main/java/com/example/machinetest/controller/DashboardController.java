package com.example.machinetest.controller;

import com.example.machinetest.dto.DashboardResponse;
import com.example.machinetest.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    @GetMapping
    public ResponseEntity<DashboardResponse> dashboard(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(new DashboardResponse("Welcome " + user.getDisplayUsername()));
    }
}