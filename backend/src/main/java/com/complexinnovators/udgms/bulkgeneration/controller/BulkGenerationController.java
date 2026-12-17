package com.complexinnovators.udgms.bulkgeneration.controller;

import com.complexinnovators.udgms.bulkgeneration.service.BulkGenerationService;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/workspaces/{workspaceId}/bulk/jobs")
public class BulkGenerationController {
    private final BulkGenerationService service;
    public BulkGenerationController(BulkGenerationService service) { this.service = service; }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> upload(@PathVariable UUID workspaceId, @RequestParam UUID documentTypeId,
                                      @RequestParam UUID templateId, @RequestPart("file") MultipartFile file,
                                      Authentication authentication) throws java.io.IOException {
        return envelope(service.upload(workspaceId, user(authentication), documentTypeId, templateId, file.getOriginalFilename(), file.getBytes()));
    }

    @PostMapping("/{jobId}/mapping")
    public Map<String, Object> mapping(@PathVariable UUID workspaceId, @PathVariable UUID jobId,
                                       @RequestBody Map<String, String> mapping,
                                       @RequestParam(defaultValue = "SKIP") String duplicatePolicy, Authentication authentication) {
        return envelope(service.mapping(workspaceId, user(authentication), jobId, mapping, duplicatePolicy));
    }

    @PostMapping("/{jobId}/start")
    public Map<String, Object> start(@PathVariable UUID workspaceId, @PathVariable UUID jobId, Authentication authentication) {
        return envelope(service.start(workspaceId, user(authentication), jobId));
    }

    @GetMapping("/{jobId}/preview")
    public Map<String, Object> preview(@PathVariable UUID workspaceId, @PathVariable UUID jobId, Authentication authentication) {
        return envelope(service.preview(workspaceId, user(authentication), jobId));
    }

    @PostMapping("/{jobId}/retry-failed")
    public Map<String, Object> retryFailed(@PathVariable UUID workspaceId, @PathVariable UUID jobId, Authentication authentication) {
        return envelope(service.retryFailed(workspaceId, user(authentication), jobId));
    }

    @GetMapping("/{jobId}")
    public Map<String, Object> get(@PathVariable UUID workspaceId, @PathVariable UUID jobId, Authentication authentication) {
        return envelope(service.get(workspaceId, user(authentication), jobId));
    }

    @PostMapping("/{jobId}/cancel")
    public Map<String, Object> cancel(@PathVariable UUID workspaceId, @PathVariable UUID jobId, Authentication authentication) {
        return envelope(service.cancel(workspaceId, user(authentication), jobId));
    }

    private UUID user(Authentication authentication) { return ((UdgmsPrincipal) authentication.getPrincipal()).id(); }
    private Map<String, Object> envelope(Object data) { return Map.of("data", data, "meta", Map.of("requestId", "", "timestamp", Instant.now().toString())); }
}
