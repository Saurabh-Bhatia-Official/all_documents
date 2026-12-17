package com.complexinnovators.udgms.category.service;

import com.complexinnovators.udgms.category.dto.*;
import com.complexinnovators.udgms.category.entity.Category;
import com.complexinnovators.udgms.category.repository.CategoryRepository;
import com.complexinnovators.udgms.documenttype.repository.DocumentTypeRepository;
import com.complexinnovators.udgms.role.repository.WorkspaceRoleRepository;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
import com.complexinnovators.udgms.workspace.repository.WorkspaceRepository;
import com.complexinnovators.udgms.workspace.repository.WorkspaceMembershipRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class CategoryService {
    private final CategoryRepository categories;
    private final WorkspaceRepository workspaces;
    private final WorkspacePermissionService permissionService;
    private final WorkspaceRoleRepository roles;
    private final WorkspaceMembershipRepository memberships;
    private final DocumentTypeRepository documentTypes;
    private final FeatureEntitlementService entitlements;
    public CategoryService(CategoryRepository categories,WorkspaceRepository workspaces,
                           WorkspacePermissionService permissionService,WorkspaceRoleRepository roles,
                           WorkspaceMembershipRepository memberships,DocumentTypeRepository documentTypes,
                           FeatureEntitlementService entitlements){
        this.categories=categories;this.workspaces=workspaces;this.permissionService=permissionService;this.roles=roles;this.memberships=memberships;this.documentTypes=documentTypes;this.entitlements=entitlements;
    }
    @Transactional(readOnly=true)
    public List<CategoryResponse> list(UUID workspaceId,UUID userId){
        permissionService.require(workspaceId,userId,"category:read");
        UUID orgId=organizationId(workspaceId);String role=membershipRole(workspaceId,userId);
        return categories.findAllByOrganizationIdOrderBySortOrderAscNameAsc(orgId).stream()
                .filter(c->"ACTIVE".equals(c.getStatus())&&( "ADMIN".equals(role)||c.getVisibilityRoles().contains("ALL")||c.getVisibilityRoles().contains(role)))
                .map(CategoryResponse::from).toList();
    }
    @Transactional(readOnly=true)
    public CategoryResponse get(UUID workspaceId,UUID categoryId,UUID userId){
        permissionService.require(workspaceId,userId,"category:read");UUID orgId=organizationId(workspaceId);
        Category c=requireCategory(orgId,categoryId);String role=membershipRole(workspaceId,userId);
        if(!"ADMIN".equals(role)&&(!"ACTIVE".equals(c.getStatus())||(!c.getVisibilityRoles().contains("ALL")&&!c.getVisibilityRoles().contains(role))))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Category was not found");
        return CategoryResponse.from(c);
    }
    @Transactional
    public CategoryResponse create(UUID workspaceId,UUID userId,CreateCategoryRequest request){
        permissionService.require(workspaceId,userId,"category:create");entitlements.require(workspaceId,"category.custom");UUID orgId=organizationId(workspaceId);
        String code=request.code().trim().toUpperCase(Locale.ROOT);
        if(categories.existsByOrganizationIdAndCode(orgId,code))throw new ResponseStatusException(HttpStatus.CONFLICT,"Category code already exists");
        validateParent(orgId,request.parentId());Set<String> visible=validateVisibility(workspaceId,request.visibleToRoles());
        Category c=new Category(orgId,request.parentId(),code,request.name().trim(),request.icon(),request.sortOrder()==null?0:request.sortOrder(),visible,false);
        return CategoryResponse.from(categories.save(c));
    }
    @Transactional
    public CategoryResponse update(UUID workspaceId,UUID categoryId,UUID userId,UpdateCategoryRequest request){
        permissionService.require(workspaceId,userId,"category:update");UUID orgId=organizationId(workspaceId);
        Category c=requireCategory(orgId,categoryId);validateParent(orgId,request.parentId());
        Set<String> visible=request.visibleToRoles()==null?null:validateVisibility(workspaceId,request.visibleToRoles());
        c.update(request.name(),request.icon(),request.parentId(),request.sortOrder(),visible);
        return CategoryResponse.from(c);
    }
    @Transactional
    public void reorder(UUID workspaceId,UUID userId,ReorderCategoriesRequest request){
        permissionService.require(workspaceId,userId,"category:update");UUID orgId=organizationId(workspaceId);
        if(new HashSet<>(request.categoryIds()).size()!=request.categoryIds().size())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Category IDs must be unique");
        List<Category> ordered=request.categoryIds().stream().map(id->requireCategory(orgId,id)).toList();
        for(int i=0;i<ordered.size();i++)ordered.get(i).setSortOrder(i+1);
    }
    @Transactional
    public void archive(UUID workspaceId,UUID categoryId,UUID userId){
        permissionService.require(workspaceId,userId,"category:archive");Category c=requireCategory(organizationId(workspaceId),categoryId);
        if(c.isSystemCategory())throw new ResponseStatusException(HttpStatus.CONFLICT,"System categories cannot be archived");
        if(categories.existsByParentIdAndStatus(categoryId,"ACTIVE"))throw new ResponseStatusException(HttpStatus.CONFLICT,"Archive or move active subcategories first");
        if(documentTypes.existsByCategoryIdAndStatus(categoryId,"ACTIVE"))throw new ResponseStatusException(HttpStatus.CONFLICT,"Category has active document types");
        c.archive();
    }
    @Transactional
    public void restore(UUID workspaceId,UUID categoryId,UUID userId){
        permissionService.require(workspaceId,userId,"category:archive");requireCategory(organizationId(workspaceId),categoryId).restore();
    }
    private Set<String> validateVisibility(UUID workspaceId,Set<String> requested){
        if(requested==null||requested.isEmpty())return Set.of("ALL");
        Set<String> normalized=new HashSet<>();
        for(String name:requested){String value=name.trim();if(!"ALL".equals(value)&&roles.findByWorkspaceIdAndName(workspaceId,value).isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unknown workspace role in visibility: "+value);normalized.add(value);}
        return Set.copyOf(normalized);
    }
    private void validateParent(UUID orgId,UUID parentId){if(parentId!=null){Category parent=requireCategory(orgId,parentId);if(!"ACTIVE".equals(parent.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Parent category is archived");}}
    private Category requireCategory(UUID orgId,UUID id){return categories.findByIdAndOrganizationId(id,orgId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Category was not found"));}
    private UUID organizationId(UUID workspaceId){return workspaces.findById(workspaceId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Workspace was not found")).getOrganization().getId();}
    private String membershipRole(UUID workspaceId,UUID userId){return memberships.findByWorkspace_IdAndUser_Id(workspaceId,userId)
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Workspace was not found")).getRole();}
}
