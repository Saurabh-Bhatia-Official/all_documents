package com.complexinnovators.udgms.role.dto;
import com.complexinnovators.udgms.role.entity.WorkspaceRole;
import java.util.Set;
import java.util.UUID;
public record RoleResponse(UUID id, UUID workspaceId, String name, String description,
                           boolean systemRole, Set<String> permissions) {
    public static RoleResponse from(WorkspaceRole role) {
        return new RoleResponse(role.getId(), role.getWorkspaceId(), role.getName(), role.getDescription(),
                role.isSystemRole(), role.getPermissions().stream().map(p -> p.getCode()).collect(java.util.stream.Collectors.toUnmodifiableSet()));
    }
}
