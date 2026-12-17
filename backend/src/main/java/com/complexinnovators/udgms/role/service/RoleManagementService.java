package com.complexinnovators.udgms.role.service;

import com.complexinnovators.udgms.permission.entity.Permission;
import com.complexinnovators.udgms.permission.repository.PermissionRepository;
import com.complexinnovators.udgms.role.dto.*;
import com.complexinnovators.udgms.role.entity.WorkspaceRole;
import com.complexinnovators.udgms.role.repository.WorkspaceRoleRepository;
import com.complexinnovators.udgms.workspace.entity.WorkspaceMembership;
import com.complexinnovators.udgms.workspace.repository.WorkspaceMembershipRepository;
import com.complexinnovators.udgms.workspace.repository.WorkspaceRepository;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class RoleManagementService {
    private final WorkspaceRoleRepository roles;
    private final PermissionRepository permissions;
    private final WorkspaceMembershipRepository memberships;
    private final WorkspaceRepository workspaces;
    private final WorkspacePermissionService permissionService;
    private final FeatureEntitlementService entitlements;
    public RoleManagementService(WorkspaceRoleRepository roles, PermissionRepository permissions,
                                WorkspaceMembershipRepository memberships, WorkspaceRepository workspaces,
                                WorkspacePermissionService permissionService,
                                FeatureEntitlementService entitlements) {
        this.roles=roles; this.permissions=permissions; this.memberships=memberships; this.workspaces=workspaces;
        this.permissionService=permissionService;
        this.entitlements=entitlements;
    }
    @Transactional(readOnly=true)
    public List<RoleResponse> list(UUID workspaceId, UUID userId) {
        permissionService.require(workspaceId,userId,"workspace:read");
        return roles.findAllByWorkspaceIdOrderByName(workspaceId).stream().map(RoleResponse::from).toList();
    }
    @Transactional
    public RoleResponse create(UUID workspaceId, UUID userId, CreateRoleRequest request) {
        requireAdmin(workspaceId,userId);
        entitlements.require(workspaceId,"roles.custom");
        String name=request.name().trim();
        if (name.equalsIgnoreCase("ADMIN") || name.equalsIgnoreCase("MEMBER") || roles.existsByWorkspaceIdAndName(workspaceId,name))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Role name is already reserved");
        return RoleResponse.from(roles.save(new WorkspaceRole(workspaceId,name,request.description())));
    }
    @Transactional
    public RoleResponse setPermissions(UUID workspaceId, UUID roleId, UUID userId, SetRolePermissionsRequest request) {
        requireAdmin(workspaceId,userId);
        entitlements.require(workspaceId,"roles.custom");
        WorkspaceRole role=roles.findById(roleId).filter(r -> r.getWorkspaceId().equals(workspaceId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Role was not found"));
        if (role.isSystemRole()) throw new ResponseStatusException(HttpStatus.CONFLICT,"System role permissions cannot be changed");
        Set<String> requested=request.permissionCodes();
        List<Permission> found=permissions.findAllById(requested);
        if (found.size()!=requested.size()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"One or more permission codes are unknown");
        role.setPermissions(new LinkedHashSet<>(found));
        return RoleResponse.from(role);
    }
    @Transactional
    public void assign(UUID workspaceId, UUID memberId, String roleName, UUID requesterId) {
        requireAdmin(workspaceId,requesterId);
        entitlements.require(workspaceId,"roles.custom");
        WorkspaceMembership member=memberships.findByWorkspace_IdAndUser_Id(workspaceId,memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Workspace member was not found"));
        WorkspaceRole role=roles.findByWorkspaceIdAndName(workspaceId,roleName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Role was not found"));
        if ("ADMIN".equals(member.getRole()) && !"ADMIN".equals(roleName)
                && memberships.countByWorkspace_IdAndRole(workspaceId,"ADMIN")<=1)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"The last workspace admin cannot be demoted");
        member.setRole(role.getName());
    }
    private void requireAdmin(UUID workspaceId, UUID userId) {
        if (!workspaces.existsById(workspaceId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Workspace was not found");
        memberships.findByWorkspace_IdAndUser_IdAndRole(workspaceId,userId,"ADMIN")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,"Workspace admin access is required"));
    }
    private void requireMember(UUID workspaceId, UUID userId) {
        if (!workspaces.existsById(workspaceId) || !memberships.existsByWorkspace_IdAndUser_Id(workspaceId,userId))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Workspace was not found");
    }
}
