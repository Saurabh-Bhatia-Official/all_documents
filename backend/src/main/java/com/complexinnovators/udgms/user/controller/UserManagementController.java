package com.complexinnovators.udgms.user.controller;

import com.complexinnovators.udgms.security.UdgmsPrincipal;
import com.complexinnovators.udgms.user.dto.UpdateUserProfileRequest;
import com.complexinnovators.udgms.user.dto.WorkspaceMemberResponse;
import com.complexinnovators.udgms.user.service.UserManagementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/workspaces/{workspaceId}/members")
public class UserManagementController {
    private final UserManagementService service;
    public UserManagementController(UserManagementService service) { this.service=service; }
    @GetMapping
    public Map<String,Object> list(@PathVariable UUID workspaceId,@RequestParam(required=false) String query,Authentication auth) {
        return envelope(service.list(workspaceId,principal(auth),query));
    }
    @PatchMapping("/{userId}/profile")
    public Map<String,Object> updateProfile(@PathVariable UUID workspaceId,@PathVariable UUID userId,
                                            @Valid @RequestBody UpdateUserProfileRequest request,Authentication auth) {
        var user=service.updateProfile(workspaceId,userId,principal(auth),request);
        return envelope(Map.of("userId",user.getId(),"email",user.getEmail(),"fullName",user.getFullName(),"status",user.getStatus().name()));
    }
    @PostMapping("/{userId}/deactivate")
    public ResponseEntity<Void> deactivate(@PathVariable UUID workspaceId,@PathVariable UUID userId,Authentication auth) {
        service.deactivate(workspaceId,userId,principal(auth)); return ResponseEntity.noContent().build();
    }
    @PostMapping("/{userId}/activate")
    public ResponseEntity<Void> activate(@PathVariable UUID workspaceId,@PathVariable UUID userId,Authentication auth) {
        service.activate(workspaceId,userId,principal(auth)); return ResponseEntity.noContent().build();
    }
    private UUID principal(Authentication auth) { return ((UdgmsPrincipal)auth.getPrincipal()).id(); }
    private Map<String,Object> envelope(Object data) { return Map.of("data",data,"meta",Map.of("requestId","","timestamp", Instant.now().toString())); }
}
