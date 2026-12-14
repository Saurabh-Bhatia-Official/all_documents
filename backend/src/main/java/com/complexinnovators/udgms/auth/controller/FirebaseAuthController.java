package com.complexinnovators.udgms.auth.controller;

import com.complexinnovators.udgms.auth.dto.RegisterRequest;
import com.complexinnovators.udgms.auth.dto.RegisterResponse;
import com.complexinnovators.udgms.auth.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/auth/firebase")
@ConditionalOnProperty(name = "firebase.enabled", havingValue = "true")
public class FirebaseAuthController {
    private final RegistrationService registrationService;

    public FirebaseAuthController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = RegisterResponse.from(registrationService.register(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(success(response));
    }

    private Map<String, Object> success(Object data) {
        return Map.of("data", data,
                "meta", Map.of("requestId", "", "timestamp", Instant.now().toString()));
    }
}
