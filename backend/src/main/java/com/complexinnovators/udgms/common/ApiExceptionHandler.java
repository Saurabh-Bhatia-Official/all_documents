package com.complexinnovators.udgms.common;

import com.complexinnovators.udgms.auth.service.EmailAlreadyRegisteredException;
import com.complexinnovators.udgms.auth.service.FirebaseProfileException;
import com.complexinnovators.udgms.auth.service.FirebaseRegistrationUnavailableException;
import com.complexinnovators.udgms.auth.service.InvalidCredentialsException;
import com.complexinnovators.udgms.auth.service.InvalidRefreshTokenException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    ResponseEntity<Map<String, Object>> handleDuplicateEmail(EmailAlreadyRegisteredException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "error", Map.of("code", "CONFLICT", "message", exception.getMessage(), "status", 409)
        ));
    }

    @ExceptionHandler(FirebaseProfileException.class)
    ResponseEntity<Map<String, Object>> handleFirebaseProfile(FirebaseProfileException exception) {
        return ResponseEntity.badRequest().body(Map.of(
                "error", Map.of("code", "INVALID_AUTH_PROFILE", "message", exception.getMessage(), "status", 400)
        ));
    }

    @ExceptionHandler(FirebaseRegistrationUnavailableException.class)
    ResponseEntity<Map<String, Object>> handleFirebaseRegistration(FirebaseRegistrationUnavailableException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "error", Map.of("code", "AUTH_PROVIDER_UNAVAILABLE", "message", exception.getMessage(), "status", 503)
        ));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ResponseEntity<Map<String, Object>> handleInvalidCredentials(InvalidCredentialsException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "error", Map.of("code", "INVALID_CREDENTIALS", "message", exception.getMessage(), "status", 401)
        ));
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    ResponseEntity<Map<String, Object>> handleInvalidRefreshToken(InvalidRefreshTokenException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "error", Map.of("code", "INVALID_REFRESH_TOKEN", "message", exception.getMessage(), "status", 401)
        ));
    }

}
