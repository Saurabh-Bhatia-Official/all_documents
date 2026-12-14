package com.complexinnovators.udgms.workspace.dto;

import com.complexinnovators.udgms.workspace.entity.Workspace;

import java.util.UUID;

public record WorkspaceResponse(UUID id, UUID organizationId, String organizationName,
                                String name, String slug) {
    public static WorkspaceResponse from(Workspace workspace) {
        return new WorkspaceResponse(workspace.getId(), workspace.getOrganization().getId(),
                workspace.getOrganization().getName(), workspace.getName(), workspace.getSlug());
    }
}
