package com.example.machinetest.auth;

import com.example.machinetest.dto.SignupRequest;
import com.example.machinetest.dto.SignupResponse;
import com.example.machinetest.country.BlockedCountryPolicy;
import com.example.machinetest.country.CountryDetectionService;
import com.example.machinetest.entity.User;
import com.example.machinetest.entity.UserType;
import com.example.machinetest.exception.BlockedCountryException;
import com.example.machinetest.exception.DuplicateEmailException;
import com.example.machinetest.exception.DuplicateUsernameException;
import com.example.machinetest.exception.InvalidCredentialsException;
import com.example.machinetest.repository.UserRepository;
import java.util.Optional;
import java.util.UUID;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import com.example.machinetest.security.JwtService;
import com.example.machinetest.security.TokenRevocationService;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private TokenRevocationService tokenRevocationService;

    @Mock
    private CountryDetectionService countryDetectionService;

    @Mock
    private HttpServletRequest httpRequest;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
            userRepository,
            passwordEncoder,
            countryDetectionService,
                new BlockedCountryPolicy("SY,AF,IR"),
                authenticationManager,
                jwtService,
                tokenRevocationService);
        when(countryDetectionService.detectCountry(httpRequest)).thenReturn("US");
    }

    @Test
    void rejectsDuplicateUsername() {
        SignupRequest request = validRequest();
        when(userRepository.findByUsername(request.username())).thenReturn(Optional.of(new User()));

        assertThrows(DuplicateUsernameException.class, () -> authService.register(request, httpRequest));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void rejectsDuplicateEmail() {
        SignupRequest request = validRequest();
        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(new User()));

        assertThrows(DuplicateEmailException.class, () -> authService.register(request, httpRequest));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void hashesPasswordAndRegistersUser() {
        SignupRequest request = validRequest();
        UUID userId = UUID.randomUUID();
        when(passwordEncoder.encode(request.password())).thenReturn("$2a$hashed-password");
        when(userRepository.save(any(User.class))).thenReturn(new User(userId));

        SignupResponse response = authService.register(request, httpRequest);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals("$2a$hashed-password", savedUser.getPassword());
        assertEquals("US", savedUser.getCountry());
        assertTrue(savedUser.isEnabled());
        assertEquals("User registered successfully", response.message());
        assertEquals(userId, response.userId());
        assertNotNull(savedUser.getUserType());
    }

        @Test
        void returnsLoginResponseForValidCredentials() {
        SignupRequest signupRequest = validRequest();
        User user = new User(UUID.randomUUID());
        user.setUsername(signupRequest.username());
        user.setEmail(signupRequest.email());
        user.setUserType(signupRequest.userType());
        when(userRepository.findByEmail(signupRequest.email())).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(86_400_000L);

        LoginResponse response = authService.login(
            new com.example.machinetest.dto.LoginRequest(signupRequest.email(), signupRequest.password()));

        assertEquals("Login successful", response.message());
        assertEquals("jwt-token", response.token());
        assertEquals(86_400_000L, response.expiresIn());
        assertEquals(user.getUsername(), response.user().username());
        }

        @Test
        void rejectsInvalidPassword() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("invalid"));

        assertThrows(InvalidCredentialsException.class, () -> authService.login(
            new com.example.machinetest.dto.LoginRequest("test_user@example.com", "wrong")));
        }

        @Test
        void rejectsUnknownEmail() {
        when(authenticationManager.authenticate(any()))
            .thenThrow(new org.springframework.security.core.userdetails.UsernameNotFoundException("missing"));

        assertThrows(InvalidCredentialsException.class, () -> authService.login(
            new com.example.machinetest.dto.LoginRequest("missing_user@example.com", "Test@123")));
        }

    @Test
    void rejectsSignupFromSyria() {
        assertBlockedCountry("SY");
    }

    @Test
    void rejectsSignupFromAfghanistan() {
        assertBlockedCountry("AF");
    }

    @Test
    void rejectsSignupFromIran() {
        assertBlockedCountry("IR");
    }

    private void assertBlockedCountry(String countryCode) {
        when(countryDetectionService.detectCountry(httpRequest)).thenReturn(countryCode);

        assertThrows(BlockedCountryException.class, () -> authService.register(validRequest(), httpRequest));
        verify(userRepository, never()).save(any(User.class));
    }

    private SignupRequest validRequest() {
        return new SignupRequest(
                "testuser01", "test_user@example.com", "Test@123", UserType.STANDARD_USER);
    }
}