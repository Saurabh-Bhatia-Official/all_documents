package com.complexinnovators.udgms.template.entity;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="template_versions",uniqueConstraints=@UniqueConstraint(columnNames={"template_id","version_no"}))
public class TemplateVersion {
    @Id private UUID id;
    @Column(name="organization_id",nullable=false,updatable=false) private UUID organizationId;
    @Column(name="template_id",nullable=false,updatable=false) private UUID templateId;
    @Column(name="version_no",nullable=false,updatable=false) private int versionNo;
    @Column(nullable=false,length=20) private String status;
    @JdbcTypeCode(SqlTypes.JSON) @Column(nullable=false,columnDefinition="jsonb") private JsonNode layout;
    @Column(name="schema_version",nullable=false) private int schemaVersion=1;
    @Column(name="published_at") private Instant publishedAt;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    protected TemplateVersion(){}
    public TemplateVersion(UUID orgId,UUID templateId,int versionNo,JsonNode layout){this.id=UUID.randomUUID();this.organizationId=orgId;this.templateId=templateId;this.versionNo=versionNo;this.layout=layout.deepCopy();this.status="DRAFT";this.createdAt=Instant.now();}
    public UUID getId(){return id;} public UUID getTemplateId(){return templateId;} public int getVersionNo(){return versionNo;}
    public String getStatus(){return status;} public JsonNode getLayout(){return layout;} public Instant getPublishedAt(){return publishedAt;}
    public void updateLayout(JsonNode layout){if(!"DRAFT".equals(status))throw new IllegalStateException("Published template versions are immutable");this.layout=layout.deepCopy();}
    public void publish(Instant at){if(!"DRAFT".equals(status))throw new IllegalStateException("Only draft versions can be published");this.status="PUBLISHED";this.publishedAt=at;}
}
