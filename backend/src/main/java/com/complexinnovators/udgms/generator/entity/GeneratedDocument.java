package com.complexinnovators.udgms.generator.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="documents",uniqueConstraints=@UniqueConstraint(columnNames={"id","organization_id"}))
public class GeneratedDocument {
 @Id private UUID id; @Column(name="organization_id",nullable=false,updatable=false) private UUID organizationId;
 @Column(name="workspace_id",nullable=false,updatable=false) private UUID workspaceId; @Column(name="document_type_id",nullable=false,updatable=false) private UUID documentTypeId;
 @Column(name="template_id",nullable=false,updatable=false) private UUID templateId; @Column(name="template_version_no",nullable=false,updatable=false) private int templateVersionNo;
 @Column(name="document_number",length=120) private String documentNumber; @Column(nullable=false,length=30) private String state;
 @Column(nullable=false,length=10) private String language; @Column(name="created_by",nullable=false,updatable=false) private UUID createdBy;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt; @Column(name="updated_at",nullable=false) private Instant updatedAt;
 @Version @Column(nullable=false) private long version;
 protected GeneratedDocument(){}
 public GeneratedDocument(UUID org,UUID ws,UUID type,UUID template,int templateVersion,String number,String language,UUID creator){id=UUID.randomUUID();organizationId=org;workspaceId=ws;documentTypeId=type;templateId=template;templateVersionNo=templateVersion;documentNumber=number;this.language=language;createdBy=creator;state="GENERATED";createdAt=Instant.now();updatedAt=createdAt;}
 public UUID getId(){return id;} public UUID getOrganizationId(){return organizationId;} public UUID getWorkspaceId(){return workspaceId;} public UUID getDocumentTypeId(){return documentTypeId;} public UUID getTemplateId(){return templateId;} public int getTemplateVersionNo(){return templateVersionNo;} public String getDocumentNumber(){return documentNumber;} public String getState(){return state;} public String getLanguage(){return language;} public UUID getCreatedBy(){return createdBy;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
 public long getVersion(){return version;}
 public void markEdited(){updatedAt=Instant.now();}
}
