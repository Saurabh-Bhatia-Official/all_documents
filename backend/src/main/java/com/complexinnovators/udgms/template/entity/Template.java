package com.complexinnovators.udgms.template.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="templates")
public class Template {
    @Id private UUID id;
    @Column(name="organization_id",nullable=false,updatable=false) private UUID organizationId;
    @Column(name="workspace_id") private UUID workspaceId;
    @Column(name="document_type_id",nullable=false,updatable=false) private UUID documentTypeId;
    @Column(name="owner_id") private UUID ownerId;
    @Column(nullable=false,length=200) private String name;
    @Column(nullable=false,length=1000) private String description;
    @Column(nullable=false,length=20) private String scope;
    @Column(nullable=false,length=20) private String status="DRAFT";
    @Column(name="current_version_no") private Integer currentVersionNo;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected Template(){}
    public Template(UUID orgId,UUID workspaceId,UUID typeId,UUID ownerId,String name,String description,String scope){
        this.id=UUID.randomUUID();this.organizationId=orgId;this.workspaceId=workspaceId;this.documentTypeId=typeId;this.ownerId=ownerId;
        this.name=name;this.description=description==null?"":description;this.scope=scope;this.createdAt=Instant.now();this.updatedAt=this.createdAt;
    }
    public UUID getId(){return id;} public UUID getOrganizationId(){return organizationId;} public UUID getWorkspaceId(){return workspaceId;}
    public UUID getDocumentTypeId(){return documentTypeId;} public UUID getOwnerId(){return ownerId;} public String getName(){return name;}
    public String getDescription(){return description;} public String getScope(){return scope;} public String getStatus(){return status;}
    public Integer getCurrentVersionNo(){return currentVersionNo;}
    public void setCurrentVersionNo(Integer number){this.currentVersionNo=number;this.updatedAt=Instant.now();}
    public void publish(Integer number){this.status="PUBLISHED";this.currentVersionNo=number;this.updatedAt=Instant.now();}
    public void archive(){this.status="ARCHIVED";this.updatedAt=Instant.now();}
}
