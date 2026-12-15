package com.complexinnovators.udgms.user.dto;
import com.complexinnovators.udgms.workspace.entity.WorkspaceMembership;
import java.time.Instant;
import java.util.UUID;
public record WorkspaceMemberResponse(UUID userId, String email, String fullName, String status,
                                       String role, Instant joinedAt) {
    public static WorkspaceMemberResponse from(WorkspaceMembership membership) {
        var user=membership.getUser();
        return new WorkspaceMemberResponse(user.getId(),user.getEmail(),user.getFullName(),
                user.getStatus().name(),membership.getRole(),membership.getJoinedAt());
    }
}
