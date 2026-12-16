package com.complexinnovators.udgms.documenttype.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="document_type_schema_versions", uniqueConstraints=@UniqueConstraint(columnNames={"document_type_id","schema_version"}))
public class DocumentTypeSchemaVersion {
    @Id private UUID id;
    @Column(name="organization_id",nullable=false,updatable=false) private UUID organizationId;
    @Column(name="document_type_id",nullable=false,updatable=false) private UUID documentTypeId;
    @Column(name="schema_version",nullable=false,updatable=false) private int schemaVersion;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name="field_schema",nullable=false,updatable=false,columnDefinition="jsonb") private JsonNode fieldSchema;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    protected DocumentTypeSchemaVersion(){}
    public DocumentTypeSchemaVersion(UUID organizationId,UUID typeId,int schemaVersion,JsonNode fieldSchema){this.id=UUID.randomUUID();this.organizationId=organizationId;this.documentTypeId=typeId;this.schemaVersion=schemaVersion;this.fieldSchema=fieldSchema.deepCopy();this.createdAt=Instant.now();}
}
