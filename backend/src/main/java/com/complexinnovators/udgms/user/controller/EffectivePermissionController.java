package com.complexinnovators.udgms.user.controller;

import com.complexinnovators.udgms.security.FirebasePrincipal;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import com.complexinnovators.udgms.user.repository.UserRepository;
import com.complexinnovators.udgms.user.service.EffectivePermissionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
public class EffectivePermissionController {
    private final EffectivePermissionService service;
    private final UserRepository users;
    public EffectivePermissionController(EffectivePermissionService service, UserRepository users) {
        this.service=service; this.users=users;
    }
    @GetMapping("/users/me/permissions")
    public Map<String,Object> effectivePermissions(Authentication authentication) {
        UUID userId;
        Object principal=authentication.getPrincipal();
        if (principal instanceof UdgmsPrincipal manual) userId=manual.id();
        else if (principal instanceof FirebasePrincipal firebase) userId=users.findByFirebaseUid(firebase.uid())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User profile was not found")).getId();
        else throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Unsupported user identity");
        return Map.of("data",service.getForUser(userId),"meta",Map.of("requestId","","timestamp", Instant.now().toString()));
    }
}
