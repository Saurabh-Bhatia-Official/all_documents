package com.complexinnovators.udgms.role.controller;

import com.complexinnovators.udgms.permission.repository.PermissionRepository;
import com.complexinnovators.udgms.role.dto.*;
import com.complexinnovators.udgms.role.service.RoleManagementService;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
public class RoleController {
    private final RoleManagementService service;
    private final PermissionRepository permissions;
    public RoleController(RoleManagementService service, PermissionRepository permissions) { this.service=service; this.permissions=permissions; }
    @GetMapping("/permissions")
    public Map<String,Object> permissions() {
        var data=permissions.findAll().stream().map(p -> Map.of("code",p.getCode(),"description",p.getDescription())).toList();
        return envelope(data);
    }
    @GetMapping("/workspaces/{workspaceId}/roles")
    public Map<String,Object> list(@PathVariable UUID workspaceId, Authentication auth) {
        return envelope(service.list(workspaceId,principal(auth)));
    }
    @PostMapping("/workspaces/{workspaceId}/roles")
    public ResponseEntity<Map<String,Object>> create(@PathVariable UUID workspaceId, @Valid @RequestBody CreateRoleRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(envelope(service.create(workspaceId,principal(auth),request)));
    }
    @PutMapping("/workspaces/{workspaceId}/roles/{roleId}/permissions")
    public Map<String,Object> permissions(@PathVariable UUID workspaceId,@PathVariable UUID roleId,
                                          @Valid @RequestBody SetRolePermissionsRequest request,Authentication auth) {
        return envelope(service.setPermissions(workspaceId,roleId,principal(auth),request));
    }
    @PutMapping("/workspaces/{workspaceId}/members/{userId}/role")
    public ResponseEntity<Void> assign(@PathVariable UUID workspaceId,@PathVariable UUID userId,
                                       @RequestBody Map<String,String> body,Authentication auth) {
        service.assign(workspaceId,userId,body.getOrDefault("role", ""),principal(auth));
        return ResponseEntity.noContent().build();
    }
    private UUID principal(Authentication auth) { return ((UdgmsPrincipal)auth.getPrincipal()).id(); }
    private Map<String,Object> envelope(Object data) { return Map.of("data",data,"meta",Map.of("requestId","","timestamp", Instant.now().toString())); }
}
