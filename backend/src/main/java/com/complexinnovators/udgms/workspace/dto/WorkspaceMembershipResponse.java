package com.complexinnovators.udgms.workspace.dto;

import com.complexinnovators.udgms.workspace.entity.WorkspaceMembership;

import java.time.Instant;
import java.util.UUID;

public record WorkspaceMembershipResponse(UUID id, UUID workspaceId, UUID userId,
                                           String role, Instant joinedAt) {
    public static WorkspaceMembershipResponse from(WorkspaceMembership membership) {
        return new WorkspaceMembershipResponse(membership.getId(), membership.getWorkspace().getId(),
                membership.getUser().getId(), membership.getRole(), membership.getJoinedAt());
    }
}
