package com.complexinnovators.udgms.export.controller;

import com.complexinnovators.udgms.export.service.DocumentExportService;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
public class DocumentExportController {
    private final DocumentExportService service;
    public DocumentExportController(DocumentExportService service) { this.service = service; }

    @PostMapping("/workspaces/{workspaceId}/documents/{documentId}/exports")
    public ResponseEntity<Map<String, Object>> create(@PathVariable UUID workspaceId, @PathVariable UUID documentId,
                                                       @RequestBody JsonNode body, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(envelope(service.create(workspaceId, user(authentication), documentId, body)));
    }

    @GetMapping("/workspaces/{workspaceId}/documents/{documentId}/exports")
    public Map<String, Object> history(@PathVariable UUID workspaceId, @PathVariable UUID documentId, Authentication authentication) {
        return envelope(service.history(workspaceId, user(authentication), documentId));
    }

    @GetMapping("/workspaces/{workspaceId}/exports/{exportId}")
    public Map<String, Object> get(@PathVariable UUID workspaceId, @PathVariable UUID exportId, Authentication authentication) {
        return envelope(service.get(workspaceId, user(authentication), exportId));
    }

    @GetMapping("/workspaces/{workspaceId}/exports/{exportId}/download")
    public ResponseEntity<byte[]> download(@PathVariable UUID workspaceId, @PathVariable UUID exportId, Authentication authentication) {
        var file = service.download(workspaceId, user(authentication), exportId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(file.mediaType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(file.fileName(), StandardCharsets.UTF_8).build().toString())
                .contentLength(file.content().length).body(file.content());
    }

    @GetMapping(value = "/workspaces/{workspaceId}/exports/{exportId}/preview", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> preview(@PathVariable UUID workspaceId, @PathVariable UUID exportId, Authentication authentication) {
        return ResponseEntity.ok().contentType(new MediaType("text", "html", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline").body(service.preview(workspaceId, user(authentication), exportId));
    }

    private UUID user(Authentication authentication) { return ((UdgmsPrincipal) authentication.getPrincipal()).id(); }
    private Map<String, Object> envelope(Object data) { return Map.of("data", data, "meta", Map.of("requestId", "", "timestamp", Instant.now().toString())); }
}
