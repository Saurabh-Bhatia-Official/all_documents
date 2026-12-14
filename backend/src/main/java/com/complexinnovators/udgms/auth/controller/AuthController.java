package com.complexinnovators.udgms.auth.controller;

import com.complexinnovators.udgms.auth.dto.LoginRequest;
import com.complexinnovators.udgms.auth.dto.LoginResponse;
import com.complexinnovators.udgms.auth.dto.RegisterRequest;
import com.complexinnovators.udgms.auth.dto.RegisterResponse;
import com.complexinnovators.udgms.auth.dto.RefreshRequest;
import com.complexinnovators.udgms.auth.service.ManualAuthService;
import com.complexinnovators.udgms.auth.service.RegistrationService;
import com.complexinnovators.udgms.security.FirebasePrincipal;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import com.complexinnovators.udgms.user.entity.User;
import com.complexinnovators.udgms.user.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final ManualAuthService manualAuthService;
    private final UserRepository userRepository;
    private final ObjectProvider<RegistrationService> firebaseRegistrationService;

    public AuthController(ManualAuthService manualAuthService,
                          UserRepository userRepository,
                          ObjectProvider<RegistrationService> firebaseRegistrationService) {
        this.manualAuthService = manualAuthService;
        this.userRepository = userRepository;
        this.firebaseRegistrationService = firebaseRegistrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse user = RegisterResponse.from(manualAuthService.register(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(success(user));
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest request) {
        ManualAuthService.LoginResult result = manualAuthService.login(request);
        LoginResponse response = new LoginResponse(result.accessToken(), result.expiresInSeconds(),
                result.refreshToken(), "Bearer", RegisterResponse.from(result.user()));
        return success(response);
    }

    @PostMapping("/refresh")
    public Map<String, Object> refresh(@Valid @RequestBody RefreshRequest request) {
        ManualAuthService.LoginResult result = manualAuthService.refresh(request.refreshToken());
        LoginResponse response = new LoginResponse(result.accessToken(), result.expiresInSeconds(),
                result.refreshToken(), "Bearer", RegisterResponse.from(result.user()));
        return success(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request, Authentication authentication) {
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof UdgmsPrincipal udgmsPrincipal)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        manualAuthService.logout(udgmsPrincipal.id(), request.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        User user;
        if (principal instanceof UdgmsPrincipal udgmsPrincipal) {
            UUID userId = udgmsPrincipal.id();
            user = userRepository.findById(userId).orElseThrow();
        } else if (principal instanceof FirebasePrincipal firebasePrincipal) {
            RegistrationService service = firebaseRegistrationService.getIfAvailable();
            if (service == null) {
                throw new IllegalStateException("Firebase authentication is not enabled");
            }
            user = service.syncFirebaseUser(firebasePrincipal);
        } else {
            throw new IllegalStateException("Unsupported authenticated principal");
        }
        return success(RegisterResponse.from(user));
    }

    private Map<String, Object> success(Object data) {
        return Map.of("data", data,
                "meta", Map.of("requestId", "", "timestamp", Instant.now().toString()));
    }
}
