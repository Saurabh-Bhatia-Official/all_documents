package com.complexinnovators.udgms.branding.controller;

import com.complexinnovators.udgms.branding.service.BrandingService;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/workspaces/{workspaceId}/branding-profiles")
public class BrandingController {
    private final BrandingService service;
    public BrandingController(BrandingService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@PathVariable UUID workspaceId, @RequestBody Map<String, Object> request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(envelope(service.create(workspaceId, user(auth), request)));
    }

    @GetMapping
    public Map<String, Object> list(@PathVariable UUID workspaceId, Authentication auth) {
        return envelope(service.list(workspaceId, user(auth)));
    }

    @GetMapping("/{profileId}")
    public Map<String, Object> get(@PathVariable UUID workspaceId, @PathVariable UUID profileId, Authentication auth) {
        return envelope(service.get(workspaceId, user(auth), profileId));
    }

    @PatchMapping("/{profileId}")
    public Map<String, Object> patch(@PathVariable UUID workspaceId, @PathVariable UUID profileId,
                                     @RequestBody Map<String, Object> request, Authentication auth) {
        return envelope(service.patch(workspaceId, user(auth), profileId, request));
    }

    @PostMapping("/{profileId}/set-default")
    public Map<String, Object> setDefault(@PathVariable UUID workspaceId, @PathVariable UUID profileId, Authentication auth) {
        return envelope(service.setDefault(workspaceId, user(auth), profileId));
    }

    @PostMapping(value = "/{profileId}/assets", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> upload(@PathVariable UUID workspaceId, @PathVariable UUID profileId,
                                                       @RequestParam String kind, @RequestParam("file") MultipartFile file,
                                                       @RequestParam(defaultValue = "false") boolean licensed, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(envelope(service.uploadAsset(workspaceId, user(auth), profileId, kind, file, licensed)));
    }

    @GetMapping("/assets/{assetId}/download")
    public ResponseEntity<byte[]> download(@PathVariable UUID workspaceId, @PathVariable UUID assetId, Authentication auth) {
        BrandingService.Asset asset = service.downloadAsset(workspaceId, user(auth), assetId);
        boolean attachment = "FONT".equals(asset.kind());
        String disposition = (attachment ? "attachment" : "inline") + "; filename=\"" + asset.filename() + "\"";
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.parseMediaType(asset.contentType())).body(asset.bytes());
    }

    private UUID user(Authentication auth) { return ((UdgmsPrincipal) auth.getPrincipal()).id(); }
    private Map<String, Object> envelope(Object data) { return Map.of("data", data, "meta", Map.of("requestId", "", "timestamp", Instant.now().toString())); }
}
