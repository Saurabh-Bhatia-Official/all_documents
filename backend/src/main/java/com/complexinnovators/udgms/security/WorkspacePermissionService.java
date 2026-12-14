package com.complexinnovators.udgms.security;

import com.complexinnovators.udgms.role.repository.WorkspaceRoleRepository;
import com.complexinnovators.udgms.workspace.repository.WorkspaceMembershipRepository;
import com.complexinnovators.udgms.workspace.repository.WorkspaceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.UUID;

@Service
public class WorkspacePermissionService {
    private final WorkspaceRepository workspaces;
    private final WorkspaceMembershipRepository memberships;
    private final WorkspaceRoleRepository roles;

    public WorkspacePermissionService(WorkspaceRepository workspaces, WorkspaceMembershipRepository memberships,
                                      WorkspaceRoleRepository roles) {
        this.workspaces = workspaces;
        this.memberships = memberships;
        this.roles = roles;
    }

    @Transactional(readOnly = true)
    public void require(UUID workspaceId, UUID userId, String permissionCode) {
        if (!workspaces.existsById(workspaceId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Workspace was not found");
        }
        var membership = memberships.findByWorkspace_IdAndUser_Id(workspaceId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Workspace was not found"));
        boolean granted = "ADMIN".equals(membership.getRole()) || roles
                .findByWorkspaceIdAndName(workspaceId, membership.getRole())
                .map(role -> role.getPermissions().stream().anyMatch(permission -> permissionCode.equals(permission.getCode())))
                .orElse(false);
        if (!granted) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Permission required: " + permissionCode);
        }
    }
}
