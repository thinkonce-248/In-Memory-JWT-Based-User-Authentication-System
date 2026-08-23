package com.example.machinetest.auth;

import com.example.machinetest.dto.SignupRequest;
import com.example.machinetest.dto.SignupResponse;
import com.example.machinetest.entity.UserType;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthControllerTest {

    @Test
    void returnsCreatedForSuccessfulSignup() {
        AuthService authService = mock(AuthService.class);
        AuthController controller = new AuthController(authService);
        HttpServletRequest httpRequest = mock(HttpServletRequest.class);
        SignupRequest request = new SignupRequest(
                "testuser01", "test_user@example.com", "Test@123", UserType.STANDARD_USER);
        SignupResponse response = new SignupResponse("User registered successfully", UUID.randomUUID());
        when(authService.register(request, httpRequest)).thenReturn(response);

        ResponseEntity<SignupResponse> result = controller.signup(request, httpRequest);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(response, result.getBody());
    }
}