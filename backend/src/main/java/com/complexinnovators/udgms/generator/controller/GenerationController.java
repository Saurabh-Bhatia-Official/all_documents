package com.complexinnovators.udgms.generator.controller;
import com.complexinnovators.udgms.generator.dto.GenerateDocumentRequest;
import com.complexinnovators.udgms.generator.service.GenerationService;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
@RestController @RequestMapping("/workspaces/{workspaceId}")
public class GenerationController {
 private final GenerationService service;public GenerationController(GenerationService service){this.service=service;}
 @PostMapping("/documents/validate") public Object validate(@PathVariable UUID workspaceId,@Valid @RequestBody GenerateDocumentRequest request,Authentication auth){return envelope(service.validate(workspaceId,user(auth),request));}
 @PostMapping("/documents/generate") public ResponseEntity<?> generate(@PathVariable UUID workspaceId,@RequestHeader("Idempotency-Key") String key,@Valid @RequestBody GenerateDocumentRequest request,Authentication auth){var result=service.generate(workspaceId,user(auth),key,request);return ResponseEntity.status(result.status()).body(envelope(result.data()));}
 @GetMapping("/jobs/{jobId}") public Object job(@PathVariable UUID workspaceId,@PathVariable UUID jobId,Authentication auth){return envelope(service.getJob(workspaceId,user(auth),jobId));}
 @PostMapping("/jobs/{jobId}/retry") public ResponseEntity<?> retry(@PathVariable UUID workspaceId,@PathVariable UUID jobId,Authentication auth){var result=service.retry(workspaceId,user(auth),jobId);return ResponseEntity.status(result.status()).body(envelope(result.data()));}
 private UUID user(Authentication auth){return ((UdgmsPrincipal)auth.getPrincipal()).id();}
 private Map<String,Object> envelope(Object data){return Map.of("data",data,"meta",Map.of("requestId","","timestamp",Instant.now().toString()));}
}
