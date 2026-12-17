package com.complexinnovators.udgms.signature.controller;

import com.complexinnovators.udgms.security.UdgmsPrincipal;
import com.complexinnovators.udgms.signature.service.SignatureService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
public class SignatureController {
    private final SignatureService service;
    public SignatureController(SignatureService service) { this.service = service; }

    @PostMapping("/workspaces/{workspaceId}/documents/{documentId}/signature-requests")
    public ResponseEntity<Map<String, Object>> request(@PathVariable UUID workspaceId, @PathVariable UUID documentId,
                                                       @RequestBody JsonNode body, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(envelope(service.createRequest(workspaceId, user(authentication), documentId, body)));
    }

    @GetMapping("/workspaces/{workspaceId}/signatures/requests")
    public Map<String, Object> inbox(@PathVariable UUID workspaceId, Authentication authentication) {
        return envelope(service.inbox(workspaceId, user(authentication)));
    }

    @PostMapping("/workspaces/{workspaceId}/signatures/requests/{requestId}/sign")
    public Map<String, Object> sign(@PathVariable UUID workspaceId, @PathVariable UUID requestId,
                                   @RequestBody JsonNode body, Authentication authentication) {
        return envelope(service.sign(workspaceId, user(authentication), requestId, body));
    }

    @PostMapping("/workspaces/{workspaceId}/signatures/requests/{requestId}/decline")
    public Map<String, Object> decline(@PathVariable UUID workspaceId, @PathVariable UUID requestId,
                                       @RequestBody DeclineRequest body, Authentication authentication) {
        return envelope(service.decline(workspaceId, user(authentication), requestId, body.reason()));
    }

    @GetMapping("/workspaces/{workspaceId}/signatures/requests/{requestId}/evidence")
    public Map<String, Object> evidence(@PathVariable UUID workspaceId, @PathVariable UUID requestId, Authentication authentication) {
        return envelope(service.detail(workspaceId, user(authentication), requestId));
    }

    private UUID user(Authentication authentication) { return ((UdgmsPrincipal) authentication.getPrincipal()).id(); }
    private Map<String, Object> envelope(Object data) { return Map.of("data", data, "meta", Map.of("requestId", "", "timestamp", Instant.now().toString())); }
    public record DeclineRequest(String reason) { }
}
