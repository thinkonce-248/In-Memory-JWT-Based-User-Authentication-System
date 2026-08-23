package com.example.machinetest.dto;

import com.example.machinetest.entity.UserType;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignupRequestValidationTest {

    private static Validator validator;
    private static AutoCloseable validatorFactory;

    @BeforeAll
    static void setUpValidator() {
        var factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        validatorFactory = factory;
    }

    @AfterAll
    static void closeValidator() throws Exception {
        validatorFactory.close();
    }

    @Test
    void acceptsAValidSignupRequest() {
        SignupRequest request = new SignupRequest(
                "testuser01", "test_user@example.com", "Test@123", UserType.STANDARD_USER);

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejectsInvalidUsername() {
        SignupRequest request = new SignupRequest(
                "short", "test_user@example.com", "Test@123", UserType.STANDARD_USER);

        assertTrue(fieldsWithErrors(request).contains("username"));
    }

    @Test
    void rejectsEmailWithoutAtOrUnderscore() {
        SignupRequest request = new SignupRequest(
                "testuser01", "test@example.com", "Test@123", UserType.STANDARD_USER);

        assertTrue(fieldsWithErrors(request).contains("email"));
    }

    @Test
    void rejectsPasswordMissingComplexityRequirements() {
        SignupRequest request = new SignupRequest(
                "testuser01", "test_user@example.com", "password", UserType.STANDARD_USER);

        assertTrue(fieldsWithErrors(request).contains("password"));
    }

    @Test
    void rejectsMissingUserType() {
        SignupRequest request = new SignupRequest(
                "testuser01", "test_user@example.com", "Test@123", null);

        assertTrue(fieldsWithErrors(request).contains("userType"));
    }

    private Set<String> fieldsWithErrors(SignupRequest request) {
        return validator.validate(request).stream()
                .map(error -> error.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}