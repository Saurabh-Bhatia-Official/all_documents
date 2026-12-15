package com.complexinnovators.udgms.documenttype.controller;

import com.complexinnovators.udgms.documenttype.dto.*;
import com.complexinnovators.udgms.documenttype.service.DocumentTypeService;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/workspaces/{workspaceId}/document-types")
public class DocumentTypeController {
    private final DocumentTypeService service;
    public DocumentTypeController(DocumentTypeService service){this.service=service;}
    @GetMapping public Map<String,Object> list(@PathVariable UUID workspaceId,Authentication auth){return envelope(service.list(workspaceId,userId(auth)));}
    @GetMapping("/{typeId}") public Map<String,Object> get(@PathVariable UUID workspaceId,@PathVariable UUID typeId,Authentication auth){return envelope(service.get(workspaceId,typeId,userId(auth)));}
    @PostMapping public ResponseEntity<Map<String,Object>> create(@PathVariable UUID workspaceId,@Valid @RequestBody CreateDocumentTypeRequest request,Authentication auth){
        return ResponseEntity.status(HttpStatus.CREATED).body(envelope(service.create(workspaceId,userId(auth),request)));
    }
    @PatchMapping("/{typeId}") public Map<String,Object> update(@PathVariable UUID workspaceId,@PathVariable UUID typeId,@Valid @RequestBody UpdateDocumentTypeRequest request,Authentication auth){
        return envelope(service.update(workspaceId,typeId,userId(auth),request));
    }
    @PostMapping("/{typeId}/clone") public ResponseEntity<Map<String,Object>> cloneType(@PathVariable UUID workspaceId,@PathVariable UUID typeId,@Valid @RequestBody CloneDocumentTypeRequest request,Authentication auth){
        return ResponseEntity.status(HttpStatus.CREATED).body(envelope(service.cloneType(workspaceId,typeId,userId(auth),request)));
    }
    @PostMapping("/{typeId}/activate") public ResponseEntity<Void> activate(@PathVariable UUID workspaceId,@PathVariable UUID typeId,Authentication auth){
        service.activate(workspaceId,typeId,userId(auth));return ResponseEntity.noContent().build();
    }
    @PostMapping("/{typeId}/archive") public ResponseEntity<Void> archive(@PathVariable UUID workspaceId,@PathVariable UUID typeId,Authentication auth){
        service.archive(workspaceId,typeId,userId(auth));return ResponseEntity.noContent().build();
    }
    private UUID userId(Authentication auth){return ((UdgmsPrincipal)auth.getPrincipal()).id();}
    private Map<String,Object> envelope(Object data){return Map.of("data",data,"meta",Map.of("requestId","","timestamp",Instant.now().toString()));}
}
