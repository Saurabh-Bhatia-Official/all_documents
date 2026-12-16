package com.complexinnovators.udgms.ai.controller;

import com.complexinnovators.udgms.ai.AiOperation;
import com.complexinnovators.udgms.ai.service.AiOrchestrationService;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/workspaces/{workspaceId}/ai")
public class AiController {
    private final AiOrchestrationService service;
    public AiController(AiOrchestrationService service){this.service=service;}

    public record AiRequest(@NotBlank @Size(max=4000) String instruction, @Size(max=100) Map<String,Object> input) {}
    public record AiSettings(@jakarta.validation.constraints.NotNull Boolean enabled) {}

    @PostMapping("/drafts") public Object draft(@PathVariable UUID workspaceId,@Valid @RequestBody AiRequest body,Authentication auth){return service.generate(workspaceId,user(auth),AiOperation.DRAFT,body.instruction(),body.input());}
    @PostMapping("/rewrite") public Object rewrite(@PathVariable UUID workspaceId,@Valid @RequestBody AiRequest body,Authentication auth){return service.generate(workspaceId,user(auth),AiOperation.REWRITE,body.instruction(),body.input());}
    @PostMapping("/translate") public Object translate(@PathVariable UUID workspaceId,@Valid @RequestBody AiRequest body,Authentication auth){return service.generate(workspaceId,user(auth),AiOperation.TRANSLATE,body.instruction(),body.input());}
    @PostMapping("/template-suggestions") public Object suggestions(@PathVariable UUID workspaceId,@Valid @RequestBody AiRequest body,Authentication auth){return service.generate(workspaceId,user(auth),AiOperation.TEMPLATE_SUGGESTIONS,body.instruction(),body.input());}
    @GetMapping("/usage") public Object usage(@PathVariable UUID workspaceId,Authentication auth){return Map.of("data",service.usage(workspaceId,user(auth)));}
    @PutMapping("/settings") public Object settings(@PathVariable UUID workspaceId,@Valid @RequestBody AiSettings body,Authentication auth){return Map.of("data",service.setEnabled(workspaceId,user(auth),body.enabled()));}
    private UUID user(Authentication auth){return ((UdgmsPrincipal)auth.getPrincipal()).id();}
}
