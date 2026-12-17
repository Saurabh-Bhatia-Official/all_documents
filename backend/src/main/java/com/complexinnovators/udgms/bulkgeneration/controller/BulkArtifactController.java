package com.complexinnovators.udgms.bulkgeneration.controller;

import com.complexinnovators.udgms.bulkgeneration.service.BulkGenerationService;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/workspaces/{workspaceId}/bulk")
public class BulkArtifactController {
    private final BulkGenerationService service;
    public BulkArtifactController(BulkGenerationService service) { this.service = service; }

    @GetMapping(value = "/templates/{templateId}/sample", produces = "text/csv")
    public ResponseEntity<byte[]> sample(@PathVariable UUID workspaceId, @PathVariable UUID templateId, Authentication authentication) {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bulk-sample.csv")
                .contentType(new MediaType("text", "csv")).body(service.sample(workspaceId, user(authentication), templateId));
    }

    @GetMapping(value = "/jobs/{jobId}/download", produces = "application/zip")
    public ResponseEntity<byte[]> download(@PathVariable UUID workspaceId, @PathVariable UUID jobId, Authentication authentication) {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bulk-results-" + jobId + ".zip")
                .contentType(MediaType.parseMediaType("application/zip"))
                .body(service.download(workspaceId, user(authentication), jobId));
    }

    private UUID user(Authentication authentication) { return ((UdgmsPrincipal) authentication.getPrincipal()).id(); }
}
