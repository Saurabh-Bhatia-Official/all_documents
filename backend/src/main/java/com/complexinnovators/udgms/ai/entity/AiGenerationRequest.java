package com.complexinnovators.udgms.ai.entity;

import com.complexinnovators.udgms.ai.AiOperation;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="ai_generation_requests")
public class AiGenerationRequest {
    @Id private UUID id;
    @Column(name="organization_id", nullable=false) private UUID organizationId;
    @Column(name="workspace_id", nullable=false) private UUID workspaceId;
    @Column(name="user_id", nullable=false) private UUID userId;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=32) private AiOperation operation;
    @Column(nullable=false, length=80) private String provider;
    @Column(nullable=false, length=32) private String status;
    @Column(name="created_at", nullable=false) private Instant createdAt;
    protected AiGenerationRequest() {}
    public AiGenerationRequest(UUID org, UUID workspace, UUID user, AiOperation operation, String provider, String status) {
        this.id=UUID.randomUUID(); this.organizationId=org; this.workspaceId=workspace; this.userId=user;
        this.operation=operation; this.provider=provider; this.status=status; this.createdAt=Instant.now();
    }
    public UUID getId(){return id;} public UUID getOrganizationId(){return organizationId;} public Instant getCreatedAt(){return createdAt;}
    public String getStatus(){return status;} public String getProvider(){return provider;} public AiOperation getOperation(){return operation;}
    public void setStatus(String status){this.status=status;}
}
