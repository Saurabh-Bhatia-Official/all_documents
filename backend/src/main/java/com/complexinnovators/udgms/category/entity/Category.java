package com.complexinnovators.udgms.category.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name="categories", uniqueConstraints=@UniqueConstraint(columnNames={"organization_id","code"}))
public class Category {
    @Id private UUID id;
    @Column(name="organization_id",nullable=false,updatable=false) private UUID organizationId;
    @Column(name="parent_id") private UUID parentId;
    @Column(nullable=false,length=40) private String code;
    @Column(nullable=false,length=120) private String name;
    @Column(length=80) private String icon;
    @Column(name="sort_order",nullable=false) private int sortOrder;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name="visibility_roles",nullable=false,columnDefinition="jsonb") private Set<String> visibilityRoles;
    @Column(nullable=false,length=20) private String status="ACTIVE";
    @Column(name="system_category",nullable=false) private boolean systemCategory;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected Category() {}
    public Category(UUID organizationId,UUID parentId,String code,String name,String icon,int sortOrder,Set<String> visibilityRoles,boolean systemCategory) {
        this.id=UUID.randomUUID(); this.organizationId=organizationId; this.parentId=parentId; this.code=code;
        this.name=name; this.icon=icon; this.sortOrder=sortOrder; this.visibilityRoles=Set.copyOf(visibilityRoles);
        this.systemCategory=systemCategory; this.createdAt=Instant.now(); this.updatedAt=this.createdAt;
    }
    public UUID getId(){return id;} public UUID getOrganizationId(){return organizationId;} public UUID getParentId(){return parentId;}
    public String getCode(){return code;} public String getName(){return name;} public String getIcon(){return icon;}
    public int getSortOrder(){return sortOrder;} public Set<String> getVisibilityRoles(){return visibilityRoles;}
    public String getStatus(){return status;} public boolean isSystemCategory(){return systemCategory;}
    public void update(String name,String icon,UUID parentId,Integer sortOrder,Set<String> visibilityRoles) {
        if(name!=null) this.name=name.trim(); this.icon=icon; this.parentId=parentId;
        if(sortOrder!=null) this.sortOrder=sortOrder; if(visibilityRoles!=null) this.visibilityRoles=Set.copyOf(visibilityRoles);
        this.updatedAt=Instant.now();
    }
    public void setSortOrder(int sortOrder){this.sortOrder=sortOrder;this.updatedAt=Instant.now();}
    public void archive(){this.status="ARCHIVED";this.updatedAt=Instant.now();}
    public void restore(){this.status="ACTIVE";this.updatedAt=Instant.now();}
}
