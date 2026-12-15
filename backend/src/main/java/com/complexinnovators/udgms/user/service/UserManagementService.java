package com.complexinnovators.udgms.user.service;

import com.complexinnovators.udgms.auth.entity.AuthSession;
import com.complexinnovators.udgms.auth.repository.AuthSessionRepository;
import com.complexinnovators.udgms.auth.repository.RefreshTokenRepository;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.user.dto.UpdateUserProfileRequest;
import com.complexinnovators.udgms.user.dto.WorkspaceMemberResponse;
import com.complexinnovators.udgms.user.entity.User;
import com.complexinnovators.udgms.user.repository.UserRepository;
import com.complexinnovators.udgms.workspace.entity.WorkspaceMembership;
import com.complexinnovators.udgms.workspace.repository.WorkspaceMembershipRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class UserManagementService {
    private final WorkspacePermissionService permissionService;
    private final WorkspaceMembershipRepository memberships;
    private final UserRepository users;
    private final AuthSessionRepository sessions;
    private final RefreshTokenRepository refreshTokens;
    public UserManagementService(WorkspacePermissionService permissionService,
                                 WorkspaceMembershipRepository memberships, UserRepository users,
                                 AuthSessionRepository sessions, RefreshTokenRepository refreshTokens) {
        this.permissionService=permissionService; this.memberships=memberships; this.users=users;
        this.sessions=sessions; this.refreshTokens=refreshTokens;
    }
    @Transactional(readOnly=true)
    public List<WorkspaceMemberResponse> list(UUID workspaceId, UUID requesterId, String query) {
        permissionService.require(workspaceId,requesterId,"user:read");
        String normalized=query==null || query.isBlank() ? null : query.trim();
        return memberships.searchMembers(workspaceId,normalized).stream().map(WorkspaceMemberResponse::from).toList();
    }
    @Transactional
    public User updateProfile(UUID workspaceId, UUID userId, UUID requesterId, UpdateUserProfileRequest request) {
        requireTargetMembership(workspaceId,userId);
        if (!userId.equals(requesterId)) requireAcrossTargetWorkspaces(userId,requesterId,"user:update");
        User user=users.findById(userId).orElseThrow(UserManagementService::notFound);
        user.updateFullName(request.fullName().trim());
        return user;
    }
    @Transactional
    public void deactivate(UUID workspaceId, UUID userId, UUID requesterId) {
        requireTargetMembership(workspaceId,userId);
        requireAcrossTargetWorkspaces(userId,requesterId,"user:deactivate");
        List<WorkspaceMembership> targetMemberships=memberships.findAllByUser_Id(userId);
        for (WorkspaceMembership membership : targetMemberships) {
            UUID targetWorkspaceId=membership.getWorkspace().getId();
            if ("ADMIN".equals(membership.getRole()) && memberships.countByWorkspace_IdAndRole(targetWorkspaceId,"ADMIN")<=1)
                throw new ResponseStatusException(HttpStatus.CONFLICT,"The last workspace admin cannot be deactivated");
        }
        User user=users.findById(userId).orElseThrow(UserManagementService::notFound);
        if (user.getStatus()==com.complexinnovators.udgms.user.entity.UserStatus.DEACTIVATED)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"User is already deactivated");
        user.deactivate();
        Instant now=Instant.now();
        for (AuthSession session : sessions.findAllByUser_Id(userId)) {
            session.revoke(now);
            refreshTokens.findAllBySession_Id(session.getId()).forEach(token -> token.revoke(now));
        }
    }
    @Transactional
    public void activate(UUID workspaceId, UUID userId, UUID requesterId) {
        requireTargetMembership(workspaceId,userId);
        requireAcrossTargetWorkspaces(userId,requesterId,"user:deactivate");
        User user=users.findById(userId).orElseThrow(UserManagementService::notFound);
        if (user.getStatus()!=com.complexinnovators.udgms.user.entity.UserStatus.DEACTIVATED)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"User is not deactivated");
        user.reactivate();
    }
    private void requireAcrossTargetWorkspaces(UUID targetUserId, UUID requesterId, String permission) {
        List<WorkspaceMembership> targetMemberships=memberships.findAllByUser_Id(targetUserId);
        if (targetMemberships.isEmpty()) throw notFound();
        for (WorkspaceMembership membership : targetMemberships)
            permissionService.require(membership.getWorkspace().getId(),requesterId,permission);
    }
    private void requireTargetMembership(UUID workspaceId, UUID userId) {
        if (!memberships.existsByWorkspace_IdAndUser_Id(workspaceId,userId)) throw notFound();
    }
    private static ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND,"Workspace member was not found"); }
}
