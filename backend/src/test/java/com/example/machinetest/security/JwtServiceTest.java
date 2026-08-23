package com.example.machinetest.security;

import com.example.machinetest.entity.User;
import com.example.machinetest.entity.UserType;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private JwtService jwtService;
    private User user;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        String secret = Base64.getEncoder().encodeToString(
                "01234567890123456789012345678901".getBytes(StandardCharsets.UTF_8));
        jwtService = new JwtService(secret, 86_400_000);
        user = new User(UUID.randomUUID());
        user.setUsername("testuser01");
        user.setEmail("test_user@example.com");
        user.setUserType(UserType.STANDARD_USER);
        userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password("hashed")
                .authorities("ROLE_STANDARD_USER")
                .build();
    }

    @Test
    void generatesTokenWithRequiredClaims() {
        String token = jwtService.generateToken(user);

        var claims = jwtService.extractAllClaims(token);
        assertEquals(user.getEmail(), claims.getSubject());
        assertEquals(user.getUsername(), claims.get("username"));
        assertEquals(user.getId().toString(), claims.get("userId"));
        assertEquals("STANDARD_USER", claims.get("role"));
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
    }

    @Test
    void validatesTokenForMatchingUser() {
        String token = jwtService.generateToken(user);

        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void rejectsExpiredToken() throws InterruptedException {
        String secret = Base64.getEncoder().encodeToString(
                "01234567890123456789012345678901".getBytes(StandardCharsets.UTF_8));
        JwtService expiringService = new JwtService(secret, 1);
        String token = expiringService.generateToken(user);
        Thread.sleep(10);

        assertFalse(expiringService.isTokenValid(token, userDetails));
    }

    @Test
    void rejectsMalformedToken() {
        assertFalse(jwtService.isTokenValid("not-a-jwt", userDetails));
    }
}