package com.complexinnovators.udgms.workspace.service;

import com.complexinnovators.udgms.user.entity.User;
import com.complexinnovators.udgms.user.repository.UserRepository;
import com.complexinnovators.udgms.workspace.dto.AddWorkspaceMemberRequest;
import com.complexinnovators.udgms.workspace.dto.WorkspaceMembershipResponse;
import com.complexinnovators.udgms.workspace.entity.Workspace;
import com.complexinnovators.udgms.workspace.entity.WorkspaceMembership;
import com.complexinnovators.udgms.workspace.repository.WorkspaceMembershipRepository;
import com.complexinnovators.udgms.workspace.repository.WorkspaceRepository;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class WorkspaceMembershipService {
    private static final String ADMIN = "ADMIN";
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final WorkspacePermissionService permissionService;
    private final FeatureEntitlementService entitlements;

    public WorkspaceMembershipService(WorkspaceRepository workspaceRepository,
                                      WorkspaceMembershipRepository membershipRepository,
                                      UserRepository userRepository,
                                      WorkspacePermissionService permissionService,
                                      FeatureEntitlementService entitlements) {
        this.workspaceRepository = workspaceRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.permissionService = permissionService;
        this.entitlements = entitlements;
    }

    @Transactional
    public WorkspaceMembershipResponse addMember(UUID workspaceId, UUID requesterId,
                                                 AddWorkspaceMemberRequest request) {
        permissionService.require(workspaceId, requesterId, "user:invite");
        entitlements.require(workspaceId, "team.manage");
        Workspace workspace = workspaceRepository.findById(workspaceId).orElseThrow();
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User was not found"));
        if (membershipRepository.existsByWorkspace_IdAndUser_Id(workspaceId, user.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User is already a workspace member");
        }
        WorkspaceMembership membership = membershipRepository.saveAndFlush(
                new WorkspaceMembership(workspace, user, "MEMBER"));
        return WorkspaceMembershipResponse.from(membership);
    }

    @Transactional
    public void removeMember(UUID workspaceId, UUID requesterId, UUID userId) {
        permissionService.require(workspaceId, requesterId, "user:remove");
        entitlements.require(workspaceId, "team.manage");
        WorkspaceMembership target = membershipRepository.findByWorkspace_IdAndUser_Id(workspaceId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Workspace member was not found"));
        if (ADMIN.equals(target.getRole())
                && membershipRepository.countByWorkspace_IdAndRole(workspaceId, ADMIN) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The last workspace admin cannot be removed");
        }
        membershipRepository.delete(target);
    }

}
