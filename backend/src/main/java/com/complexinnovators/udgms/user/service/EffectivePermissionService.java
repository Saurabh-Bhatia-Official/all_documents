package com.complexinnovators.udgms.user.service;

import com.complexinnovators.udgms.permission.repository.PermissionRepository;
import com.complexinnovators.udgms.role.repository.WorkspaceRoleRepository;
import com.complexinnovators.udgms.user.dto.WorkspaceEffectivePermissionsResponse;
import com.complexinnovators.udgms.user.entity.UserStatus;
import com.complexinnovators.udgms.user.repository.UserRepository;
import com.complexinnovators.udgms.workspace.repository.WorkspaceMembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class EffectivePermissionService {
    private final WorkspaceMembershipRepository memberships;
    private final WorkspaceRoleRepository roles;
    private final PermissionRepository permissions;
    private final UserRepository users;
    public EffectivePermissionService(WorkspaceMembershipRepository memberships, WorkspaceRoleRepository roles,
                                      PermissionRepository permissions, UserRepository users) {
        this.memberships=memberships; this.roles=roles; this.permissions=permissions; this.users=users;
    }
    @Transactional(readOnly=true)
    public List<WorkspaceEffectivePermissionsResponse> getForUser(UUID userId) {
        var user=users.findById(userId).orElseThrow();
        if (user.getStatus()==UserStatus.DEACTIVATED || user.getStatus()==UserStatus.LOCKED)
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"User account is not active");
        return memberships.findAllByUser_Id(userId).stream().map(membership -> {
            UUID workspaceId=membership.getWorkspace().getId();
            Set<String> codes;
            if ("ADMIN".equals(membership.getRole())) {
                codes=permissions.findAll().stream().map(p -> p.getCode()).collect(Collectors.toUnmodifiableSet());
            } else {
                codes=roles.findByWorkspaceIdAndName(workspaceId,membership.getRole())
                        .map(role -> role.getPermissions().stream().map(p -> p.getCode()).collect(Collectors.toUnmodifiableSet()))
                        .orElse(Set.of());
            }
            return new WorkspaceEffectivePermissionsResponse(workspaceId,membership.getWorkspace().getName(),membership.getRole(),codes);
        }).toList();
    }
}
