package com.complexinnovators.udgms.organization.controller;

import com.complexinnovators.udgms.organization.dto.CreateOrganizationRequest;
import com.complexinnovators.udgms.organization.service.OrganizationOnboardingService;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/organizations")
public class OrganizationController {
    private final OrganizationOnboardingService onboardingService;

    public OrganizationController(OrganizationOnboardingService onboardingService) {
        this.onboardingService = onboardingService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody CreateOrganizationRequest request,
                                                        Authentication authentication) {
        UdgmsPrincipal principal = (UdgmsPrincipal) authentication.getPrincipal();
        var created = onboardingService.create(request, principal.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(success(created));
    }

    private Map<String, Object> success(Object data) {
        return Map.of("data", data,
                "meta", Map.of("requestId", "", "timestamp", Instant.now().toString()));
    }
}
