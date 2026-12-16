package com.complexinnovators.udgms.documenttype.controller;
import com.complexinnovators.udgms.documenttype.service.FieldSchemaService;
import com.complexinnovators.udgms.security.UdgmsPrincipal;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
@RestController @RequestMapping("/workspaces/{workspaceId}/document-types/{typeId}/schema")
public class FieldSchemaController {
 private final FieldSchemaService service;public FieldSchemaController(FieldSchemaService service){this.service=service;}
 @GetMapping public Object get(@PathVariable UUID workspaceId,@PathVariable UUID typeId,Authentication a){return envelope(service.get(workspaceId,typeId,user(a)));}
 @PutMapping public Object update(@PathVariable UUID workspaceId,@PathVariable UUID typeId,@RequestBody JsonNode body,Authentication a){return envelope(service.update(workspaceId,typeId,user(a),body));}
 @PostMapping("/validate") public Object validate(@PathVariable UUID workspaceId,@PathVariable UUID typeId,@RequestBody JsonNode body,Authentication a){return envelope(service.validate(workspaceId,typeId,user(a),body));}
 @GetMapping("/preview") public Object preview(@PathVariable UUID workspaceId,@PathVariable UUID typeId,Authentication a){return envelope(service.preview(workspaceId,typeId,user(a)));}
 private UUID user(Authentication a){return ((UdgmsPrincipal)a.getPrincipal()).id();}
 private Map<String,Object> envelope(Object data){return Map.of("data",data,"meta",Map.of("requestId","","timestamp",Instant.now().toString()));}
}
