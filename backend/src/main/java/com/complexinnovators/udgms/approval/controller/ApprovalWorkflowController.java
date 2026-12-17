package com.complexinnovators.udgms.approval.controller;

import com.complexinnovators.udgms.approval.service.ApprovalWorkflowService;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
public class ApprovalWorkflowController {
    private final ApprovalWorkflowService service;
    public ApprovalWorkflowController(ApprovalWorkflowService service) { this.service = service; }

    @PostMapping("/workspaces/{workspaceId}/approval-workflows")
    public ResponseEntity<Map<String, Object>> createWorkflow(@PathVariable UUID workspaceId, @RequestBody JsonNode input, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(envelope(service.createWorkflow(workspaceId, user(auth), input)));
    }

    @GetMapping("/workspaces/{workspaceId}/approval-workflows")
    public Map<String, Object> listWorkflows(@PathVariable UUID workspaceId, Authentication auth) {
        return envelope(service.listWorkflows(workspaceId, user(auth)));
    }

    @GetMapping("/workspaces/{workspaceId}/approval-workflows/{workflowId}")
    public Map<String, Object> workflow(@PathVariable UUID workspaceId, @PathVariable UUID workflowId, Authentication auth) {
        return envelope(service.getWorkflow(workspaceId, user(auth), workflowId));
    }

    @PostMapping("/workspaces/{workspaceId}/documents/{documentId}/submit")
    public Map<String, Object> submit(@PathVariable UUID workspaceId, @PathVariable UUID documentId, Authentication auth) {
        return envelope(service.submit(workspaceId, user(auth), documentId));
    }

    @GetMapping("/workspaces/{workspaceId}/approvals/inbox")
    public Map<String, Object> inbox(@PathVariable UUID workspaceId, Authentication auth) {
        return envelope(service.inbox(workspaceId, user(auth)));
    }

    @GetMapping("/workspaces/{workspaceId}/approvals/{requestId}")
    public Map<String, Object> detail(@PathVariable UUID workspaceId, @PathVariable UUID requestId, Authentication auth) {
        return envelope(service.detail(workspaceId, user(auth), requestId));
    }

    @PostMapping("/workspaces/{workspaceId}/approvals/{requestId}/approve")
    public Map<String, Object> approve(@PathVariable UUID workspaceId, @PathVariable UUID requestId,
                                       @RequestBody(required = false) ActionRequest body, Authentication auth) {
        return act(workspaceId, requestId, "APPROVE", body, auth);
    }

    @PostMapping("/workspaces/{workspaceId}/approvals/{requestId}/reject")
    public Map<String, Object> reject(@PathVariable UUID workspaceId, @PathVariable UUID requestId,
                                      @RequestBody(required = false) ActionRequest body, Authentication auth) {
        return act(workspaceId, requestId, "REJECT", body, auth);
    }

    @PostMapping("/workspaces/{workspaceId}/approvals/{requestId}/request-changes")
    public Map<String, Object> requestChanges(@PathVariable UUID workspaceId, @PathVariable UUID requestId,
                                               @RequestBody(required = false) ActionRequest body, Authentication auth) {
        return act(workspaceId, requestId, "REQUEST_CHANGES", body, auth);
    }

    @PostMapping("/workspaces/{workspaceId}/approvals/{requestId}/delegate")
    public Map<String, Object> delegate(@PathVariable UUID workspaceId, @PathVariable UUID requestId,
                                        @RequestBody ActionRequest body, Authentication auth) {
        return act(workspaceId, requestId, "DELEGATE", body, auth);
    }

    private Map<String, Object> act(UUID workspaceId, UUID requestId, String action, ActionRequest body, Authentication auth) {
        return envelope(service.action(workspaceId, user(auth), requestId, action,
                body == null ? null : body.delegateTo(), body == null ? null : body.comment()));
    }
    private UUID user(Authentication auth) { return ((UdgmsPrincipal) auth.getPrincipal()).id(); }
    private Map<String, Object> envelope(Object data) { return Map.of("data", data, "meta", Map.of("requestId", "", "timestamp", Instant.now().toString())); }
    public record ActionRequest(UUID delegateTo, String comment) { }
}
