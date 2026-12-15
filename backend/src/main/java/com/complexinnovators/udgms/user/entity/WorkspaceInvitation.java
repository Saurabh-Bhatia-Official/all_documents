package com.complexinnovators.udgms.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workspace_invitations")
public class WorkspaceInvitation {
    @Id private UUID id;
    @Column(name="workspace_id", nullable=false, updatable=false) private UUID workspaceId;
    @Column(name="email_normalized", nullable=false, updatable=false, length=320) private String emailNormalized;
    @Column(name="role_name", nullable=false, updatable=false, length=80) private String roleName;
    @Column(name="token_hash", nullable=false, unique=true, updatable=false, length=64) private String tokenHash;
    @Column(name="invited_by", nullable=false, updatable=false) private UUID invitedBy;
    @Column(name="created_at", nullable=false, updatable=false) private Instant createdAt;
    @Column(name="expires_at", nullable=false, updatable=false) private Instant expiresAt;
    @Column(name="accepted_at") private Instant acceptedAt;
    protected WorkspaceInvitation() {}
    public WorkspaceInvitation(UUID workspaceId, String emailNormalized, String roleName, String tokenHash,
                               UUID invitedBy, Instant createdAt, Instant expiresAt) {
        this.id=UUID.randomUUID(); this.workspaceId=workspaceId; this.emailNormalized=emailNormalized;
        this.roleName=roleName; this.tokenHash=tokenHash; this.invitedBy=invitedBy;
        this.createdAt=createdAt; this.expiresAt=expiresAt;
    }
    public UUID getId(){return id;}
    public UUID getWorkspaceId(){return workspaceId;}
    public String getEmailNormalized(){return emailNormalized;}
    public String getRoleName(){return roleName;}
    public String getTokenHash(){return tokenHash;}
    public Instant getExpiresAt(){return expiresAt;}
    public Instant getAcceptedAt(){return acceptedAt;}
    public void accept(Instant at){this.acceptedAt=at;}
}
