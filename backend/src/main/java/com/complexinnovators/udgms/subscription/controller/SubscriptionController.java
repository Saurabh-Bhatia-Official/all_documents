package com.complexinnovators.udgms.subscription.controller;

import com.complexinnovators.udgms.security.UdgmsPrincipal;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/workspaces/{workspaceId}/subscription")
public class SubscriptionController {
    private final WorkspacePermissionService permissions;
    private final FeatureEntitlementService entitlements;

    public SubscriptionController(WorkspacePermissionService permissions, FeatureEntitlementService entitlements) {
        this.permissions = permissions;
        this.entitlements = entitlements;
    }

    @GetMapping
    public Map<String, Object> current(@PathVariable UUID workspaceId, Authentication authentication) {
        UUID userId = ((UdgmsPrincipal) authentication.getPrincipal()).id();
        permissions.require(workspaceId, userId, "workspace:read");
        return Map.of("data", entitlements.subscription(workspaceId));
    }
}
