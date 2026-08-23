package com.example.machinetest.auth;

import com.example.machinetest.country.BlockedCountryPolicy;
import com.example.machinetest.country.CountryDetectionService;
import com.example.machinetest.dto.LoginRequest;
import com.example.machinetest.dto.LoginResponse;
import com.example.machinetest.dto.SignupRequest;
import com.example.machinetest.dto.SignupResponse;
import com.example.machinetest.entity.User;
import com.example.machinetest.exception.BlockedCountryException;
import com.example.machinetest.exception.DuplicateEmailException;
import com.example.machinetest.exception.DuplicateUsernameException;
import com.example.machinetest.exception.InvalidCredentialsException;
import com.example.machinetest.security.JwtService;
import com.example.machinetest.security.TokenRevocationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import com.example.machinetest.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String DEFAULT_COUNTRY = "UNKNOWN";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CountryDetectionService countryDetectionService;
    private final BlockedCountryPolicy blockedCountryPolicy;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenRevocationService tokenRevocationService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            CountryDetectionService countryDetectionService,
            BlockedCountryPolicy blockedCountryPolicy,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            TokenRevocationService tokenRevocationService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.countryDetectionService = countryDetectionService;
        this.blockedCountryPolicy = blockedCountryPolicy;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.tokenRevocationService = tokenRevocationService;
    }

    @Transactional
    public SignupResponse register(SignupRequest request, HttpServletRequest httpRequest) {
        String countryCode = countryDetectionService.detectCountry(httpRequest);
        if (blockedCountryPolicy.isBlocked(countryCode)) {
            throw new BlockedCountryException();
        }

        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new DuplicateUsernameException(request.username());
        }
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new DuplicateEmailException(request.email());
        }

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setUserType(request.userType());
        user.setCountry(countryCode == null || countryCode.isBlank() ? DEFAULT_COUNTRY : countryCode);
        user.setEnabled(true);

        User savedUser = userRepository.save(user);
        return new SignupResponse("User registered successfully", savedUser.getId());
    }

    public LoginResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException();
        }

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);
        return new LoginResponse(
                "Login successful",
                jwtService.generateToken(user),
                "Bearer",
                jwtService.getExpirationMs(),
                new LoginResponse.UserSummary(
                        user.getId(), user.getUsername(), user.getEmail(), user.getUserType().name()));
    }

    public void logout(String token) {
        tokenRevocationService.revoke(token);
    }
}