package com.complexinnovators.udgms.documenttype.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="document_types", uniqueConstraints=@UniqueConstraint(columnNames={"organization_id","code"}))
public class DocumentType {
    @Id private UUID id;
    @Column(name="organization_id",nullable=false,updatable=false) private UUID organizationId;
    @Column(name="category_id",nullable=false) private UUID categoryId;
    @Column(nullable=false,length=60) private String code;
    @Column(nullable=false,length=200) private String name;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name="field_schema",nullable=false,columnDefinition="jsonb") private JsonNode fieldSchema;
    @JdbcTypeCode(SqlTypes.JSON) @Column(nullable=false,columnDefinition="jsonb") private JsonNode config;
    @Column(name="config_version",nullable=false) private int configVersion=1;
    @Column(name="schema_version",nullable=false) private int schemaVersion=1;
    @Column(nullable=false,length=20) private String status="DRAFT";
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected DocumentType(){}
    public DocumentType(UUID organizationId,UUID categoryId,String code,String name,JsonNode fieldSchema,JsonNode config){
        this.id=UUID.randomUUID();this.organizationId=organizationId;this.categoryId=categoryId;this.code=code;this.name=name;
        this.fieldSchema=fieldSchema.deepCopy();this.config=config.deepCopy();this.createdAt=Instant.now();this.updatedAt=this.createdAt;
    }
    public UUID getId(){return id;} public UUID getOrganizationId(){return organizationId;} public UUID getCategoryId(){return categoryId;}
    public String getCode(){return code;} public String getName(){return name;} public JsonNode getFieldSchema(){return fieldSchema;}
    public JsonNode getConfig(){return config;} public int getConfigVersion(){return configVersion;} public int getSchemaVersion(){return schemaVersion;} public String getStatus(){return status;}
    public void update(UUID categoryId,String name,JsonNode fieldSchema,JsonNode config){
        if(categoryId!=null)this.categoryId=categoryId;if(name!=null)this.name=name.trim();
        if(fieldSchema!=null){this.fieldSchema=fieldSchema.deepCopy();this.schemaVersion++;}if(config!=null)this.config=config.deepCopy();
        this.configVersion++;this.updatedAt=Instant.now();
    }
    public void replaceFieldSchema(JsonNode fieldSchema){if(!"DRAFT".equals(status))throw new IllegalStateException("Only draft document types can change their schema");this.fieldSchema=fieldSchema.deepCopy();this.schemaVersion++;this.updatedAt=Instant.now();}
    public void archive(){this.status="ARCHIVED";this.updatedAt=Instant.now();}
    public void activate(){this.status="ACTIVE";this.updatedAt=Instant.now();}
}
