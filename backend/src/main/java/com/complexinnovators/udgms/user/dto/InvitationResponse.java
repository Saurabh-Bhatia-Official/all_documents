package com.complexinnovators.udgms.user.dto;
import com.complexinnovators.udgms.user.entity.WorkspaceInvitation;
import java.time.Instant;
import java.util.UUID;
public record InvitationResponse(UUID id, UUID workspaceId, String email, String role, String invitationToken, Instant expiresAt) {
    public static InvitationResponse from(WorkspaceInvitation invitation, String token) {
        return new InvitationResponse(invitation.getId(), invitation.getWorkspaceId(), invitation.getEmailNormalized(), invitation.getRoleName(), token, invitation.getExpiresAt());
    }
}
