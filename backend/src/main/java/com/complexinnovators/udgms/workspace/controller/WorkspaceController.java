package com.complexinnovators.udgms.workspace.controller;

import com.complexinnovators.udgms.security.UdgmsPrincipal;
import com.complexinnovators.udgms.workspace.dto.AddWorkspaceMemberRequest;
import com.complexinnovators.udgms.workspace.dto.WorkspaceMembershipResponse;
import com.complexinnovators.udgms.workspace.dto.WorkspaceResponse;
import com.complexinnovators.udgms.workspace.repository.WorkspaceRepository;
import com.complexinnovators.udgms.workspace.service.WorkspaceMembershipService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/workspaces")
public class WorkspaceController {
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMembershipService membershipService;

    public WorkspaceController(WorkspaceRepository workspaceRepository,
                               WorkspaceMembershipService membershipService) {
        this.workspaceRepository = workspaceRepository;
        this.membershipService = membershipService;
    }

    @GetMapping
    public Map<String, Object> listMine(Authentication authentication) {
        UdgmsPrincipal principal = (UdgmsPrincipal) authentication.getPrincipal();
        var workspaces = workspaceRepository.findActiveMembershipsByUserId(principal.id())
                .stream().map(WorkspaceResponse::from).toList();
        return Map.of("data", workspaces,
                "meta", Map.of("requestId", "", "timestamp", Instant.now().toString()));
    }

    @PostMapping("/{workspaceId}/members")
    public ResponseEntity<Map<String, Object>> addMember(@PathVariable UUID workspaceId,
                                                          @Valid @RequestBody AddWorkspaceMemberRequest request,
                                                          Authentication authentication) {
        UdgmsPrincipal principal = (UdgmsPrincipal) authentication.getPrincipal();
        WorkspaceMembershipResponse member = membershipService.addMember(workspaceId, principal.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(success(member));
    }

    @DeleteMapping("/{workspaceId}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable UUID workspaceId, @PathVariable UUID userId,
                                              Authentication authentication) {
        UdgmsPrincipal principal = (UdgmsPrincipal) authentication.getPrincipal();
        membershipService.removeMember(workspaceId, principal.id(), userId);
        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> success(Object data) {
        return Map.of("data", data,
                "meta", Map.of("requestId", "", "timestamp", Instant.now().toString()));
    }
}
