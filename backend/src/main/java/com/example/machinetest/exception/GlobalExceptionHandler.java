package com.example.machinetest.exception;

import com.example.machinetest.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import java.time.Instant;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException exception, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        return ResponseEntity.badRequest().body(new ErrorResponse(
            Instant.now(), 400, "Bad Request", "Validation failed", request.getRequestURI(), errors));
    }

    @ExceptionHandler({DuplicateUsernameException.class, DuplicateEmailException.class})
    public ResponseEntity<ErrorResponse> handleDuplicate(RuntimeException exception, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(
                        Instant.now(), 409, "Conflict", exception.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(BlockedCountryException.class)
    public ResponseEntity<ErrorResponse> handleBlockedCountry(
            BlockedCountryException exception, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse(
                        Instant.now(), 403, "Forbidden", exception.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
        public ResponseEntity<ErrorResponse> handleInvalidCredentials(
            InvalidCredentialsException exception, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(new ErrorResponse(
                Instant.now(), 401, "Unauthorized", exception.getMessage(), request.getRequestURI()));
        }

        @ExceptionHandler(ProductNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleProductNotFound(
            ProductNotFoundException exception, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse(
                Instant.now(), 404, "Not Found", exception.getMessage(), request.getRequestURI()));
        }

        @ExceptionHandler(InvalidPageRequestException.class)
        public ResponseEntity<ErrorResponse> handleInvalidPageRequest(
            InvalidPageRequestException exception, HttpServletRequest request) {
        return ResponseEntity.badRequest().body(new ErrorResponse(
            Instant.now(), 400, "Bad Request", exception.getMessage(), request.getRequestURI()));
        }

        @ExceptionHandler({HttpMessageNotReadableException.class, HttpMediaTypeNotSupportedException.class})
        public ResponseEntity<ErrorResponse> handleMalformedRequest(HttpServletRequest request) {
        return ResponseEntity.badRequest().body(new ErrorResponse(
            Instant.now(), 400, "Bad Request", "Malformed request", request.getRequestURI()));
        }

        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ErrorResponse> handleDatabaseConflict(HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
            Instant.now(), 409, "Conflict", "Database constraint violation", request.getRequestURI()));
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleUnexpected(HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse(
            Instant.now(), 500, "Internal Server Error", "An unexpected error occurred", request.getRequestURI()));
    }
}