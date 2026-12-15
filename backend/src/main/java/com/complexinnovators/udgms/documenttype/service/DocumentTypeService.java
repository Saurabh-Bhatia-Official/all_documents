package com.complexinnovators.udgms.documenttype.service;

import com.complexinnovators.udgms.category.entity.Category;
import com.complexinnovators.udgms.category.repository.CategoryRepository;
import com.complexinnovators.udgms.documenttype.dto.*;
import com.complexinnovators.udgms.documenttype.entity.DocumentType;
import com.complexinnovators.udgms.documenttype.repository.DocumentTypeRepository;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.template.repository.TemplateRepository;
import com.complexinnovators.udgms.workspace.repository.WorkspaceMembershipRepository;
import com.complexinnovators.udgms.workspace.repository.WorkspaceRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class DocumentTypeService {
    private static final Set<String> FIELD_TYPES=Set.of("text","textarea","richtext","number","decimal","currency","percentage","email","phone","date","time","datetime","dropdown","multiselect","radio","checkbox","boolean","file","image","signature","address","table","calculated");
    private final DocumentTypeRepository types;
    private final CategoryRepository categories;
    private final WorkspaceRepository workspaces;
    private final WorkspaceMembershipRepository memberships;
    private final WorkspacePermissionService permissionService;
    private final TemplateRepository templates;
    public DocumentTypeService(DocumentTypeRepository types,CategoryRepository categories,WorkspaceRepository workspaces,
                               WorkspaceMembershipRepository memberships,WorkspacePermissionService permissionService,TemplateRepository templates){
        this.types=types;this.categories=categories;this.workspaces=workspaces;this.memberships=memberships;this.permissionService=permissionService;this.templates=templates;
    }
    @Transactional(readOnly=true)
    public List<DocumentTypeResponse> list(UUID workspaceId,UUID userId){
        permissionService.require(workspaceId,userId,"doctype:read");UUID orgId=organizationId(workspaceId);String role=role(workspaceId,userId);
        return types.findAllByOrganizationIdOrderByNameAsc(orgId).stream().filter(t->!"ARCHIVED".equals(t.getStatus())||"ADMIN".equals(role))
                .filter(t->visible(category(orgId,t.getCategoryId()),role)).map(DocumentTypeResponse::from).toList();
    }
    @Transactional(readOnly=true)
    public DocumentTypeResponse get(UUID workspaceId,UUID typeId,UUID userId){
        permissionService.require(workspaceId,userId,"doctype:read");UUID orgId=organizationId(workspaceId);String role=role(workspaceId,userId);
        DocumentType type=requireType(orgId,typeId);
        if(("ARCHIVED".equals(type.getStatus())&&!"ADMIN".equals(role))||!visible(category(orgId,type.getCategoryId()),role))throw notFound();
        return DocumentTypeResponse.from(type);
    }
    @Transactional
    public DocumentTypeResponse create(UUID workspaceId,UUID userId,CreateDocumentTypeRequest request){
        permissionService.require(workspaceId,userId,"doctype:create");UUID orgId=organizationId(workspaceId);
        String code=request.code().trim().toUpperCase(Locale.ROOT);
        if(types.existsByOrganizationIdAndCode(orgId,code))throw new ResponseStatusException(HttpStatus.CONFLICT,"Document type code already exists");
        requireVisibleCategory(workspaceId,orgId,request.categoryId(),userId);
        validateFieldSchema(request.fieldSchema());JsonNode config=request.config()==null?JsonNodeFactory.instance.objectNode():request.config();
        validateConfig(config);
        return DocumentTypeResponse.from(types.save(new DocumentType(orgId,request.categoryId(),code,request.name().trim(),request.fieldSchema(),config)));
    }
    @Transactional
    public DocumentTypeResponse update(UUID workspaceId,UUID typeId,UUID userId,UpdateDocumentTypeRequest request){
        permissionService.require(workspaceId,userId,"doctype:update");UUID orgId=organizationId(workspaceId);
        DocumentType type=requireType(orgId,typeId);if(!"DRAFT".equals(type.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Only draft document types can be edited");
        if(request.categoryId()!=null)requireVisibleCategory(workspaceId,orgId,request.categoryId(),userId);
        if(request.fieldSchema()!=null)validateFieldSchema(request.fieldSchema());if(request.config()!=null)validateConfig(request.config());
        type.update(request.categoryId(),request.name(),request.fieldSchema(),request.config());return DocumentTypeResponse.from(type);
    }
    @Transactional
    public DocumentTypeResponse cloneType(UUID workspaceId,UUID typeId,UUID userId,CloneDocumentTypeRequest request){
        permissionService.require(workspaceId,userId,"doctype:create");UUID orgId=organizationId(workspaceId);
        DocumentType source=requireType(orgId,typeId);if("ARCHIVED".equals(source.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Archived document types cannot be cloned");
        requireVisibleCategory(workspaceId,orgId,source.getCategoryId(),userId);
        String code=request.code().trim().toUpperCase(Locale.ROOT);if(types.existsByOrganizationIdAndCode(orgId,code))throw new ResponseStatusException(HttpStatus.CONFLICT,"Document type code already exists");
        return DocumentTypeResponse.from(types.save(new DocumentType(orgId,source.getCategoryId(),code,request.name().trim(),source.getFieldSchema(),source.getConfig())));
    }
    @Transactional
    public void activate(UUID workspaceId,UUID typeId,UUID userId){
        permissionService.require(workspaceId,userId,"doctype:update");DocumentType type=requireType(organizationId(workspaceId),typeId);
        if("ARCHIVED".equals(type.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Archived document types cannot be activated");
        validateFieldSchema(type.getFieldSchema());
        if(!templates.existsByDocumentTypeIdAndStatus(type.getId(),"PUBLISHED"))throw new ResponseStatusException(HttpStatus.CONFLICT,"A published template is required before activation");
        type.activate();
    }
    @Transactional
    public void archive(UUID workspaceId,UUID typeId,UUID userId){
        permissionService.require(workspaceId,userId,"doctype:archive");DocumentType type=requireType(organizationId(workspaceId),typeId);
        if("ARCHIVED".equals(type.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Document type is already archived");type.archive();
    }
    private void requireVisibleCategory(UUID workspaceId,UUID orgId,UUID categoryId,UUID userId){
        String role=role(workspaceId,userId);Category c=category(orgId,categoryId);
        if(!"ACTIVE".equals(c.getStatus())||!visible(c,role))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Category was not found");
    }
    private boolean visible(Category c,String role){return "ADMIN".equals(role)||c.getVisibilityRoles().contains("ALL")||c.getVisibilityRoles().contains(role);}
    private Category category(UUID orgId,UUID categoryId){return categories.findByIdAndOrganizationId(categoryId,orgId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Category was not found"));}
    private DocumentType requireType(UUID orgId,UUID typeId){return types.findByIdAndOrganizationId(typeId,orgId).orElseThrow(DocumentTypeService::notFound);}
    private UUID organizationId(UUID workspaceId){return workspaces.findById(workspaceId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Workspace was not found")).getOrganization().getId();}
    private String role(UUID workspaceId,UUID userId){return memberships.findByWorkspace_IdAndUser_Id(workspaceId,userId).orElseThrow(DocumentTypeService::notFound).getRole();}
    private static void validateConfig(JsonNode config){if(config==null||!config.isObject())throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Document type config must be a JSON object");}
    private static void validateFieldSchema(JsonNode schema){
        if(schema==null||!schema.isObject()||!schema.path("fields").isArray()||schema.path("fields").isEmpty())throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"fieldSchema must contain a non-empty fields array");
        Set<String> keys=new HashSet<>();
        for(JsonNode field:schema.path("fields")){
            String key=field.path("key").asText("").trim(),type=field.path("type").asText("").trim().toLowerCase(Locale.ROOT);
            if(key.isBlank()||!keys.add(key))throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Each field requires a unique key");
            if(!FIELD_TYPES.contains(type))throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Unsupported field type: "+type);
        }
    }
    private static ResponseStatusException notFound(){return new ResponseStatusException(HttpStatus.NOT_FOUND,"Document type was not found");}
}
