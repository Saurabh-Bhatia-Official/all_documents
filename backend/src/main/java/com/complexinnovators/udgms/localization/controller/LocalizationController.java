package com.complexinnovators.udgms.localization.controller;

import com.complexinnovators.udgms.localization.service.LocalizationService;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
public class LocalizationController {
    private final LocalizationService service;
    public LocalizationController(LocalizationService service) { this.service = service; }

    @GetMapping("/languages")
    public Map<String, Object> languages() { return envelope(service.languages()); }

    @GetMapping("/workspaces/{workspaceId}/templates/{templateId}/translations/{language}")
    public Map<String, Object> getTemplateTranslation(@PathVariable UUID workspaceId, @PathVariable UUID templateId,
                                                       @PathVariable String language, Authentication auth) {
        return envelope(service.getTemplateTranslation(workspaceId, user(auth), templateId, language));
    }

    @PutMapping("/workspaces/{workspaceId}/templates/{templateId}/translations/{language}")
    public Map<String, Object> putTemplateTranslation(@PathVariable UUID workspaceId, @PathVariable UUID templateId,
                                                       @PathVariable String language, @RequestBody JsonNode layout,
                                                       Authentication auth) {
        return envelope(service.putTemplateTranslation(workspaceId, user(auth), templateId, language, layout));
    }

    @GetMapping("/workspaces/{workspaceId}/document-types/{typeId}/translations/{language}/field-labels")
    public Map<String, Object> getFieldLabels(@PathVariable UUID workspaceId, @PathVariable UUID typeId,
                                               @PathVariable String language, Authentication auth) {
        return envelope(service.getFieldLabels(workspaceId, user(auth), typeId, language));
    }

    @PutMapping("/workspaces/{workspaceId}/document-types/{typeId}/translations/{language}/field-labels")
    public Map<String, Object> putFieldLabels(@PathVariable UUID workspaceId, @PathVariable UUID typeId,
                                               @PathVariable String language, @RequestBody Map<String, String> labels,
                                               Authentication auth) {
        return envelope(service.putFieldLabels(workspaceId, user(auth), typeId, language, labels));
    }

    private UUID user(Authentication auth) { return ((UdgmsPrincipal) auth.getPrincipal()).id(); }
    private Map<String, Object> envelope(Object data) { return Map.of("data", data, "meta", Map.of("requestId", "", "timestamp", Instant.now().toString())); }
}
