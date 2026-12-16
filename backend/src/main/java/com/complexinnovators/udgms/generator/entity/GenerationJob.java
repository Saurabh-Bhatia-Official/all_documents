package com.complexinnovators.udgms.generator.entity;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="generation_jobs")
public class GenerationJob {
 @Id private UUID id; @Column(name="organization_id",nullable=false,updatable=false) private UUID organizationId; @Column(name="workspace_id",nullable=false,updatable=false) private UUID workspaceId;
 @Column(name="document_type_id",nullable=false,updatable=false) private UUID documentTypeId; @Column(name="template_id",nullable=false,updatable=false) private UUID templateId; @Column(name="template_version_no",nullable=false,updatable=false) private int templateVersionNo;
 @Column(name="idempotency_key",length=128,updatable=false) private String idempotencyKey;
 @Column(name="created_by",nullable=false,updatable=false) private UUID createdBy; @Column(nullable=false,length=20) private String status;
 @JdbcTypeCode(SqlTypes.JSON) @Column(name="input_values",nullable=false,columnDefinition="jsonb") private JsonNode inputValues;
 @JdbcTypeCode(SqlTypes.JSON) @Column(columnDefinition="jsonb") private JsonNode result;
 @Column(name="error_code",length=40) private String errorCode; @Column(name="error_message",length=1000) private String errorMessage;
 @Column(name="retry_count",nullable=false) private int retryCount; @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt; @Column(name="started_at") private Instant startedAt; @Column(name="finished_at") private Instant finishedAt;
 protected GenerationJob(){}
 public GenerationJob(UUID org,UUID ws,UUID type,UUID template,int templateVersion,UUID creator,String idempotencyKey,JsonNode values){id=UUID.randomUUID();organizationId=org;workspaceId=ws;documentTypeId=type;templateId=template;templateVersionNo=templateVersion;createdBy=creator;this.idempotencyKey=idempotencyKey;inputValues=values.deepCopy();status="QUEUED";createdAt=Instant.now();}
 public void start(){status="RUNNING";startedAt=Instant.now();}
 public void succeed(JsonNode result){status="SUCCEEDED";this.result=result.deepCopy();errorCode=null;errorMessage=null;finishedAt=Instant.now();}
 public void fail(String code,String message,JsonNode result){status="FAILED";errorCode=code;errorMessage=message;this.result=result==null?null:result.deepCopy();finishedAt=Instant.now();}
 public void retry(){if(!"FAILED".equals(status)||retryCount>=3)throw new IllegalStateException("Job cannot be retried");retryCount++;status="QUEUED";errorCode=null;errorMessage=null;result=null;finishedAt=null;startedAt=null;}
 public UUID getId(){return id;} public UUID getOrganizationId(){return organizationId;} public UUID getWorkspaceId(){return workspaceId;} public UUID getDocumentTypeId(){return documentTypeId;} public UUID getTemplateId(){return templateId;} public int getTemplateVersionNo(){return templateVersionNo;} public UUID getCreatedBy(){return createdBy;} public String getIdempotencyKey(){return idempotencyKey;} public String getStatus(){return status;} public JsonNode getInputValues(){return inputValues;} public JsonNode getResult(){return result;} public String getErrorCode(){return errorCode;} public String getErrorMessage(){return errorMessage;} public int getRetryCount(){return retryCount;} public Instant getCreatedAt(){return createdAt;} public Instant getStartedAt(){return startedAt;} public Instant getFinishedAt(){return finishedAt;}
}
