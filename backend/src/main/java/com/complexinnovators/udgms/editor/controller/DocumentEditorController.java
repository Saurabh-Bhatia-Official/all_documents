package com.complexinnovators.udgms.editor.controller;

import com.complexinnovators.udgms.editor.dto.PreviewDocumentRequest;
import com.complexinnovators.udgms.editor.dto.RegenerateDocumentRequest;
import com.complexinnovators.udgms.editor.dto.UpdateDocumentContentRequest;
import com.complexinnovators.udgms.editor.service.DocumentEditorService;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/workspaces/{workspaceId}/documents/{documentId}")
public class DocumentEditorController {
    private final DocumentEditorService service;

    public DocumentEditorController(DocumentEditorService service) {
        this.service = service;
    }

    @GetMapping("/content")
    public Map<String, Object> content(@PathVariable UUID workspaceId, @PathVariable UUID documentId,
                                       Authentication authentication) {
        return envelope(service.getContent(workspaceId, documentId, user(authentication)));
    }

    @PutMapping("/content")
    public Map<String, Object> update(@PathVariable UUID workspaceId, @PathVariable UUID documentId,
                                      @Valid @RequestBody UpdateDocumentContentRequest request,
                                      Authentication authentication) {
        return envelope(service.updateContent(workspaceId, documentId, user(authentication), request));
    }

    @PostMapping("/regenerate")
    public Map<String, Object> regenerate(@PathVariable UUID workspaceId, @PathVariable UUID documentId,
                                          @Valid @RequestBody RegenerateDocumentRequest request,
                                          Authentication authentication) {
        return envelope(service.regenerate(workspaceId, documentId, user(authentication), request));
    }

    @PostMapping("/preview")
    public Map<String, Object> preview(@PathVariable UUID workspaceId, @PathVariable UUID documentId,
                                       @RequestBody(required = false) PreviewDocumentRequest request,
                                       Authentication authentication) {
        JsonNode layout = request == null ? null : request.layout();
        return envelope(service.preview(workspaceId, documentId, user(authentication), layout));
    }

    private UUID user(Authentication authentication) {
        return ((UdgmsPrincipal) authentication.getPrincipal()).id();
    }

    private Map<String, Object> envelope(Object data) {
        return Map.of("data", data,
                "meta", Map.of("requestId", "", "timestamp", Instant.now().toString()));
    }
}
