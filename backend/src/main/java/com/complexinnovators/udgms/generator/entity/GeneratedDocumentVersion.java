package com.complexinnovators.udgms.generator.entity;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="document_versions",uniqueConstraints=@UniqueConstraint(columnNames={"document_id","version_no"}))
public class GeneratedDocumentVersion {
 @Id private UUID id; @Column(name="organization_id",nullable=false,updatable=false) private UUID organizationId; @Column(name="document_id",nullable=false,updatable=false) private UUID documentId;
 @Column(name="version_no",nullable=false,updatable=false) private int versionNo;
 @JdbcTypeCode(SqlTypes.JSON) @Column(nullable=false,columnDefinition="jsonb") private JsonNode content;
 @JdbcTypeCode(SqlTypes.JSON) @Column(name="field_values",nullable=false,columnDefinition="jsonb") private JsonNode fieldValues;
 @Column(name="content_hash",nullable=false,length=64,updatable=false) private String contentHash; @Column(name="created_by",nullable=false,updatable=false) private UUID createdBy;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 protected GeneratedDocumentVersion(){}
 public GeneratedDocumentVersion(UUID org,UUID document,int version,JsonNode content,JsonNode values,String hash,UUID creator){id=UUID.randomUUID();organizationId=org;documentId=document;versionNo=version;this.content=content.deepCopy();fieldValues=values.deepCopy();contentHash=hash;createdBy=creator;createdAt=Instant.now();}
 public UUID getId(){return id;} public UUID getOrganizationId(){return organizationId;} public UUID getDocumentId(){return documentId;} public int getVersionNo(){return versionNo;} public JsonNode getContent(){return content.deepCopy();} public JsonNode getFieldValues(){return fieldValues.deepCopy();} public String getContentHash(){return contentHash;} public UUID getCreatedBy(){return createdBy;} public Instant getCreatedAt(){return createdAt;}
}
