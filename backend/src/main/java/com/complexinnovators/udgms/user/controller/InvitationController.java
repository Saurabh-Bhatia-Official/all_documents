package com.complexinnovators.udgms.user.controller;

import com.complexinnovators.udgms.security.UdgmsPrincipal;
import com.complexinnovators.udgms.user.dto.CreateInvitationRequest;
import com.complexinnovators.udgms.user.service.InvitationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.time.Instant;
import java.util.UUID;

@RestController
public class InvitationController {
    private final InvitationService service;
    public InvitationController(InvitationService service) { this.service=service; }
    @PostMapping("/workspaces/{workspaceId}/invitations")
    public ResponseEntity<Map<String,Object>> invite(@PathVariable UUID workspaceId,
                                                      @Valid @RequestBody CreateInvitationRequest request,
                                                      Authentication authentication) {
        UUID userId=((UdgmsPrincipal)authentication.getPrincipal()).id();
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("data",service.invite(workspaceId,userId,request),
                "meta",Map.of("requestId","","timestamp",Instant.now().toString())));
    }
    @PostMapping("/users/invitations/accept")
    public ResponseEntity<Void> accept(@RequestBody Map<String,String> body,Authentication authentication) {
        UUID userId=((UdgmsPrincipal)authentication.getPrincipal()).id();
        service.accept(body.get("invitationToken"),userId);
        return ResponseEntity.noContent().build();
    }
}
