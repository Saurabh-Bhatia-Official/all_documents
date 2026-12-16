package com.complexinnovators.udgms.generator.entity;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="idempotency_keys",uniqueConstraints=@UniqueConstraint(columnNames={"organization_id","workspace_id","idempotency_key"}))
public class IdempotencyRecord {
 @Id private UUID id; @Column(name="organization_id",nullable=false,updatable=false) private UUID organizationId; @Column(name="workspace_id",nullable=false,updatable=false) private UUID workspaceId;
 @Column(name="idempotency_key",nullable=false,length=128,updatable=false) private String idempotencyKey; @Column(name="request_hash",nullable=false,length=64,updatable=false) private String requestHash;
 @Column(name="response_status") private Integer responseStatus; @JdbcTypeCode(SqlTypes.JSON) @Column(columnDefinition="jsonb") private JsonNode response;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt; @Column(name="expires_at",nullable=false) private Instant expiresAt;
 protected IdempotencyRecord(){}
 public IdempotencyRecord(UUID org,UUID ws,String key,String hash){id=UUID.randomUUID();organizationId=org;workspaceId=ws;this.idempotencyKey=key;requestHash=hash;createdAt=Instant.now();expiresAt=createdAt.plusSeconds(86400);}
 public void complete(int status,JsonNode response){responseStatus=status;this.response=response.deepCopy();}
 public UUID getId(){return id;} public String getRequestHash(){return requestHash;} public Integer getResponseStatus(){return responseStatus;} public JsonNode getResponse(){return response;} public Instant getExpiresAt(){return expiresAt;}
}
