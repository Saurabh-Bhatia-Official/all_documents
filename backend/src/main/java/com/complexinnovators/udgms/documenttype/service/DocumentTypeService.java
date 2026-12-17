package com.complexinnovators.udgms.documenttype.service;

import com.complexinnovators.udgms.category.entity.Category;
import com.complexinnovators.udgms.category.repository.CategoryRepository;
import com.complexinnovators.udgms.documenttype.dto.*;
import com.complexinnovators.udgms.documenttype.entity.DocumentType;
import com.complexinnovators.udgms.documenttype.entity.DocumentTypeSchemaVersion;
import com.complexinnovators.udgms.documenttype.repository.DocumentTypeRepository;
import com.complexinnovators.udgms.documenttype.repository.DocumentTypeSchemaVersionRepository;
import com.complexinnovators.udgms.documenttype.service.FieldSchemaValidator;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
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
    private final DocumentTypeRepository types;
    private final CategoryRepository categories;
    private final WorkspaceRepository workspaces;
    private final WorkspaceMembershipRepository memberships;
    private final WorkspacePermissionService permissionService;
    private final TemplateRepository templates;
    private final DocumentTypeSchemaVersionRepository schemaVersions;
    private final FieldSchemaValidator schemaValidator;
    private final FeatureEntitlementService entitlements;
    public DocumentTypeService(DocumentTypeRepository types,CategoryRepository categories,WorkspaceRepository workspaces,
                               WorkspaceMembershipRepository memberships,WorkspacePermissionService permissionService,TemplateRepository templates,
                               DocumentTypeSchemaVersionRepository schemaVersions,FieldSchemaValidator schemaValidator,
                               FeatureEntitlementService entitlements){
        this.types=types;this.categories=categories;this.workspaces=workspaces;this.memberships=memberships;this.permissionService=permissionService;this.templates=templates;this.schemaVersions=schemaVersions;this.schemaValidator=schemaValidator;this.entitlements=entitlements;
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
        permissionService.require(workspaceId,userId,"doctype:create");entitlements.require(workspaceId,"doctype.custom");UUID orgId=organizationId(workspaceId);
        String code=request.code().trim().toUpperCase(Locale.ROOT);
        if(types.existsByOrganizationIdAndCode(orgId,code))throw new ResponseStatusException(HttpStatus.CONFLICT,"Document type code already exists");
        requireVisibleCategory(workspaceId,orgId,request.categoryId(),userId);
        validateFieldSchema(request.fieldSchema());JsonNode config=request.config()==null?JsonNodeFactory.instance.objectNode():request.config();
        validateConfig(config);DocumentType type=types.save(new DocumentType(orgId,request.categoryId(),code,request.name().trim(),request.fieldSchema(),config));
        schemaVersions.save(new DocumentTypeSchemaVersion(orgId,type.getId(),type.getSchemaVersion(),type.getFieldSchema()));return DocumentTypeResponse.from(type);
    }
    @Transactional
    public DocumentTypeResponse update(UUID workspaceId,UUID typeId,UUID userId,UpdateDocumentTypeRequest request){
        permissionService.require(workspaceId,userId,"doctype:update");entitlements.require(workspaceId,"doctype.custom");UUID orgId=organizationId(workspaceId);
        DocumentType type=requireType(orgId,typeId);if(!"DRAFT".equals(type.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Only draft document types can be edited");
        if(request.categoryId()!=null)requireVisibleCategory(workspaceId,orgId,request.categoryId(),userId);
        if(request.fieldSchema()!=null)validateFieldSchema(request.fieldSchema());if(request.config()!=null)validateConfig(request.config());
        type.update(request.categoryId(),request.name(),request.fieldSchema(),request.config());if(request.fieldSchema()!=null)schemaVersions.save(new DocumentTypeSchemaVersion(orgId,type.getId(),type.getSchemaVersion(),type.getFieldSchema()));return DocumentTypeResponse.from(type);
    }
    @Transactional
    public DocumentTypeResponse cloneType(UUID workspaceId,UUID typeId,UUID userId,CloneDocumentTypeRequest request){
        permissionService.require(workspaceId,userId,"doctype:create");entitlements.require(workspaceId,"doctype.custom");UUID orgId=organizationId(workspaceId);
        DocumentType source=requireType(orgId,typeId);if("ARCHIVED".equals(source.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Archived document types cannot be cloned");
        requireVisibleCategory(workspaceId,orgId,source.getCategoryId(),userId);
        String code=request.code().trim().toUpperCase(Locale.ROOT);if(types.existsByOrganizationIdAndCode(orgId,code))throw new ResponseStatusException(HttpStatus.CONFLICT,"Document type code already exists");
        DocumentType clone=types.save(new DocumentType(orgId,source.getCategoryId(),code,request.name().trim(),source.getFieldSchema(),source.getConfig()));schemaVersions.save(new DocumentTypeSchemaVersion(orgId,clone.getId(),clone.getSchemaVersion(),clone.getFieldSchema()));return DocumentTypeResponse.from(clone);
    }
    @Transactional
    public void activate(UUID workspaceId,UUID typeId,UUID userId){
        permissionService.require(workspaceId,userId,"doctype:update");entitlements.require(workspaceId,"doctype.custom");DocumentType type=requireType(organizationId(workspaceId),typeId);
        if("ARCHIVED".equals(type.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Archived document types cannot be activated");
        validateFieldSchema(type.getFieldSchema());
        if(!templates.existsByDocumentTypeIdAndStatus(type.getId(),"PUBLISHED"))throw new ResponseStatusException(HttpStatus.CONFLICT,"A published template is required before activation");
        type.activate();
    }
    @Transactional
    public void archive(UUID workspaceId,UUID typeId,UUID userId){
        permissionService.require(workspaceId,userId,"doctype:archive");entitlements.require(workspaceId,"doctype.custom");DocumentType type=requireType(organizationId(workspaceId),typeId);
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
    private void validateFieldSchema(JsonNode schema){List<Map<String,Object>> errors=schemaValidator.validate(schema);if(!errors.isEmpty())throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,errors.toString());}
    private static ResponseStatusException notFound(){return new ResponseStatusException(HttpStatus.NOT_FOUND,"Document type was not found");}
}
