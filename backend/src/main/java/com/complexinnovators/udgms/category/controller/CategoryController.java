package com.complexinnovators.udgms.category.controller;

import com.complexinnovators.udgms.category.dto.*;
import com.complexinnovators.udgms.category.service.CategoryService;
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
@RequestMapping("/workspaces/{workspaceId}/categories")
public class CategoryController {
    private final CategoryService service;
    public CategoryController(CategoryService service){this.service=service;}
    @GetMapping public Map<String,Object> list(@PathVariable UUID workspaceId,Authentication auth){return envelope(service.list(workspaceId,userId(auth)));}
    @GetMapping("/{categoryId}") public Map<String,Object> get(@PathVariable UUID workspaceId,@PathVariable UUID categoryId,Authentication auth){return envelope(service.get(workspaceId,categoryId,userId(auth)));}
    @PostMapping public ResponseEntity<Map<String,Object>> create(@PathVariable UUID workspaceId,@Valid @RequestBody CreateCategoryRequest request,Authentication auth){
        return ResponseEntity.status(HttpStatus.CREATED).body(envelope(service.create(workspaceId,userId(auth),request)));
    }
    @PatchMapping("/{categoryId}") public Map<String,Object> update(@PathVariable UUID workspaceId,@PathVariable UUID categoryId,
             @Valid @RequestBody UpdateCategoryRequest request,Authentication auth){return envelope(service.update(workspaceId,categoryId,userId(auth),request));}
    @PutMapping("/order") public ResponseEntity<Void> reorder(@PathVariable UUID workspaceId,@Valid @RequestBody ReorderCategoriesRequest request,Authentication auth){
        service.reorder(workspaceId,userId(auth),request);return ResponseEntity.noContent().build();
    }
    @PostMapping("/{categoryId}/archive") public ResponseEntity<Void> archive(@PathVariable UUID workspaceId,@PathVariable UUID categoryId,Authentication auth){
        service.archive(workspaceId,categoryId,userId(auth));return ResponseEntity.noContent().build();
    }
    @PostMapping("/{categoryId}/restore") public ResponseEntity<Void> restore(@PathVariable UUID workspaceId,@PathVariable UUID categoryId,Authentication auth){
        service.restore(workspaceId,categoryId,userId(auth));return ResponseEntity.noContent().build();
    }
    private UUID userId(Authentication auth){return ((UdgmsPrincipal)auth.getPrincipal()).id();}
    private Map<String,Object> envelope(Object data){return Map.of("data",data,"meta",Map.of("requestId","","timestamp", Instant.now().toString()));}
}
