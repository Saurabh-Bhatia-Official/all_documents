package com.complexinnovators.udgms.organization.dto;

import com.complexinnovators.udgms.organization.entity.Organization;
import com.complexinnovators.udgms.workspace.entity.Workspace;

import java.util.UUID;

public record OrganizationOnboardingResponse(
        UUID organizationId,
        String organizationName,
        String organizationSlug,
        UUID workspaceId,
        String workspaceName,
        String workspaceSlug,
        String role
) {
    public static OrganizationOnboardingResponse created(Organization org, Workspace workspace) {
        return new OrganizationOnboardingResponse(org.getId(), org.getName(), org.getSlug(),
                workspace.getId(), workspace.getName(), workspace.getSlug(), "ADMIN");
    }
}
