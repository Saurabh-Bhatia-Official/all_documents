package com.complexinnovators.udgms.template.controller;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import com.complexinnovators.udgms.template.dto.*;
import com.complexinnovators.udgms.template.service.TemplateService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
@RestController @RequestMapping("/workspaces/{workspaceId}/templates")
public class TemplateController {
 private final TemplateService service; public TemplateController(TemplateService service){this.service=service;}
 @GetMapping public Object list(@PathVariable UUID workspaceId,Authentication a){return envelope(service.list(workspaceId,user(a)));}
 @GetMapping("/{id}") public Object get(@PathVariable UUID workspaceId,@PathVariable UUID id,Authentication a){return envelope(service.get(workspaceId,id,user(a)));}
 @GetMapping("/{id}/versions") public Object versions(@PathVariable UUID workspaceId,@PathVariable UUID id,Authentication a){return envelope(service.listVersions(workspaceId,id,user(a)));}
 @PostMapping public ResponseEntity<?> create(@PathVariable UUID workspaceId,@Valid @RequestBody CreateTemplateRequest r,Authentication a){return ResponseEntity.status(HttpStatus.CREATED).body(envelope(service.create(workspaceId,user(a),r)));}
 @PostMapping("/import") public ResponseEntity<?> importTemplate(@PathVariable UUID workspaceId,@Valid @RequestBody CreateTemplateRequest r,Authentication a){return ResponseEntity.status(HttpStatus.CREATED).body(envelope(service.importTemplate(workspaceId,user(a),r)));}
 @PostMapping("/{id}/duplicate") public ResponseEntity<?> duplicate(@PathVariable UUID workspaceId,@PathVariable UUID id,@Valid @RequestBody DuplicateTemplateRequest r,Authentication a){return ResponseEntity.status(HttpStatus.CREATED).body(envelope(service.duplicate(workspaceId,id,user(a),r)));}
 @PostMapping("/{id}/versions") public ResponseEntity<?> newVersion(@PathVariable UUID workspaceId,@PathVariable UUID id,@Valid @RequestBody CreateTemplateVersionRequest r,Authentication a){return ResponseEntity.status(HttpStatus.CREATED).body(envelope(service.createVersion(workspaceId,id,user(a),r)));}
 @PutMapping("/{id}/versions/{version}/layout") public Object updateLayout(@PathVariable UUID workspaceId,@PathVariable UUID id,@PathVariable int version,@Valid @RequestBody CreateTemplateVersionRequest r,Authentication a){return envelope(service.updateLayout(workspaceId,id,version,user(a),r));}
 @PostMapping("/{id}/versions/{version}/publish") public Object publish(@PathVariable UUID workspaceId,@PathVariable UUID id,@PathVariable int version,Authentication a){return envelope(service.publish(workspaceId,id,version,user(a)));}
 @PostMapping("/{id}/versions/{version}/validate") public Object validate(@PathVariable UUID workspaceId,@PathVariable UUID id,@PathVariable int version,Authentication a){return envelope(service.validateLayout(workspaceId,id,version,user(a)));}
 @PostMapping("/{id}/versions/{version}/preview") public Object versionPreview(@PathVariable UUID workspaceId,@PathVariable UUID id,@PathVariable int version,@Valid @RequestBody PreviewTemplateRequest r,Authentication a){return envelope(service.preview(workspaceId,id,user(a),version,r));}
 @PostMapping("/{id}/archive") public Object archive(@PathVariable UUID workspaceId,@PathVariable UUID id,Authentication a){return envelope(service.archive(workspaceId,id,user(a)));}
 @PostMapping("/{id}/preview") public Object preview(@PathVariable UUID workspaceId,@PathVariable UUID id,@RequestParam(defaultValue="1") int version,@Valid @RequestBody PreviewTemplateRequest r,Authentication a){return envelope(service.preview(workspaceId,id,user(a),version,r));}
 private UUID user(Authentication a){return ((UdgmsPrincipal)a.getPrincipal()).id();}
 private Map<String,Object> envelope(Object d){return Map.of("data",d,"meta",Map.of("requestId","","timestamp",Instant.now().toString()));}
}
