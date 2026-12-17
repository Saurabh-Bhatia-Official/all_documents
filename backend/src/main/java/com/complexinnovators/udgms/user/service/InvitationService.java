package com.complexinnovators.udgms.user.service;

import com.complexinnovators.udgms.role.entity.WorkspaceRole;
import com.complexinnovators.udgms.role.repository.WorkspaceRoleRepository;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
import com.complexinnovators.udgms.user.dto.CreateInvitationRequest;
import com.complexinnovators.udgms.user.dto.InvitationResponse;
import com.complexinnovators.udgms.user.entity.User;
import com.complexinnovators.udgms.user.entity.UserStatus;
import com.complexinnovators.udgms.user.entity.WorkspaceInvitation;
import com.complexinnovators.udgms.user.repository.UserRepository;
import com.complexinnovators.udgms.user.repository.WorkspaceInvitationRepository;
import com.complexinnovators.udgms.workspace.entity.Workspace;
import com.complexinnovators.udgms.workspace.entity.WorkspaceMembership;
import com.complexinnovators.udgms.workspace.repository.WorkspaceMembershipRepository;
import com.complexinnovators.udgms.workspace.repository.WorkspaceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

@Service
public class InvitationService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final WorkspacePermissionService permissionService;
    private final WorkspaceRoleRepository roleRepository;
    private final WorkspaceMembershipRepository membershipRepository;
    private final WorkspaceInvitationRepository invitationRepository;
    private final WorkspaceRepository workspaceRepository;
    private final UserRepository userRepository;
    private final FeatureEntitlementService entitlements;
    public InvitationService(WorkspacePermissionService permissionService, WorkspaceRoleRepository roleRepository,
                             WorkspaceMembershipRepository membershipRepository,
                             WorkspaceInvitationRepository invitationRepository, WorkspaceRepository workspaceRepository,
                             UserRepository userRepository, FeatureEntitlementService entitlements) {
        this.permissionService=permissionService; this.roleRepository=roleRepository;
        this.membershipRepository=membershipRepository; this.invitationRepository=invitationRepository;
        this.workspaceRepository=workspaceRepository; this.userRepository=userRepository;
        this.entitlements=entitlements;
    }
    @Transactional
    public InvitationResponse invite(UUID workspaceId, UUID inviterId, CreateInvitationRequest request) {
        permissionService.require(workspaceId,inviterId,"user:invite");
        entitlements.require(workspaceId,"users.manage");
        String email=request.email().trim().toLowerCase(Locale.ROOT);
        User user=userRepository.findByEmailNormalized(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Only registered users can be invited currently"));
        if (user.getStatus()==UserStatus.DEACTIVATED || user.getStatus()==UserStatus.LOCKED)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"This account cannot be invited");
        if (membershipRepository.existsByWorkspace_IdAndUser_Id(workspaceId,user.getId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"User is already a workspace member");
        WorkspaceRole targetRole=roleRepository.findByWorkspaceIdAndName(workspaceId,request.role().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Role was not found"));
        var inviter=membershipRepository.findByWorkspace_IdAndUser_Id(workspaceId,inviterId).orElseThrow();
        if (!"ADMIN".equals(inviter.getRole())) {
            WorkspaceRole inviterRole=roleRepository.findByWorkspaceIdAndName(workspaceId,inviter.getRole())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,"Inviter role is not configured"));
            if (!inviterRole.getPermissions().containsAll(targetRole.getPermissions()))
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You cannot grant permissions you do not have");
        }
        Instant now=Instant.now();
        if (invitationRepository.existsByWorkspaceIdAndEmailNormalizedAndAcceptedAtIsNullAndExpiresAtAfter(workspaceId,email,now))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"An active invitation already exists for this email");
        String token=createToken();
        WorkspaceInvitation invitation=invitationRepository.save(new WorkspaceInvitation(workspaceId,email,targetRole.getName(),
                hash(token),inviterId,now,now.plus(7, ChronoUnit.DAYS)));
        return InvitationResponse.from(invitation,token);
    }
    @Transactional
    public void accept(String rawToken, UUID userId) {
        if (rawToken==null || rawToken.isBlank()) throw invalidInvitation();
        WorkspaceInvitation invitation=invitationRepository.findByTokenHashForUpdate(hash(rawToken))
                .orElseThrow(InvitationService::invalidInvitation);
        if (invitation.getAcceptedAt()!=null) throw new ResponseStatusException(HttpStatus.CONFLICT,"Invitation was already accepted");
        Instant now=Instant.now();
        if (!invitation.getExpiresAt().isAfter(now)) throw new ResponseStatusException(HttpStatus.GONE,"Invitation has expired");
        User user=userRepository.findById(userId).orElseThrow(InvitationService::invalidInvitation);
        if (!invitation.getEmailNormalized().equalsIgnoreCase(user.getEmail().trim())) throw invalidInvitation();
        if (user.getStatus()==UserStatus.DEACTIVATED || user.getStatus()==UserStatus.LOCKED)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"This account cannot accept invitations");
        if (membershipRepository.existsByWorkspace_IdAndUser_Id(invitation.getWorkspaceId(),userId))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"User is already a workspace member");
        Workspace workspace=workspaceRepository.findById(invitation.getWorkspaceId())
                .orElseThrow(InvitationService::invalidInvitation);
        entitlements.require(workspace.getId(),"users.manage");
        membershipRepository.save(new WorkspaceMembership(workspace,user,invitation.getRoleName()));
        invitation.accept(now);
    }
    private static String createToken() {
        byte[] bytes=new byte[32]; RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
    private static String hash(String token) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException("SHA-256 is not available",e); }
    }
    private static ResponseStatusException invalidInvitation() { return new ResponseStatusException(HttpStatus.NOT_FOUND,"Invitation was not found"); }
}
