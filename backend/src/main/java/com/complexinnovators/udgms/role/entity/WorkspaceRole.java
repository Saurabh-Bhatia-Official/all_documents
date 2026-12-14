package com.complexinnovators.udgms.role.entity;

import com.complexinnovators.udgms.permission.entity.Permission;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "workspace_roles", uniqueConstraints = @UniqueConstraint(columnNames = {"workspace_id", "name"}))
public class WorkspaceRole {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false, updatable = false) private UUID workspaceId;
    @Column(nullable = false, length = 80) private String name;
    @Column(nullable = false, length = 300) private String description;
    @Column(name = "system_role", nullable = false) private boolean systemRole;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "role_permissions", joinColumns = @JoinColumn(name = "role_id"), inverseJoinColumns = @JoinColumn(name = "permission_code"))
    private Set<Permission> permissions = new LinkedHashSet<>();
    protected WorkspaceRole() {}
    public WorkspaceRole(UUID workspaceId, String name, String description) {
        this.id = UUID.randomUUID(); this.workspaceId = workspaceId; this.name = name;
        this.description = description == null ? "" : description; this.createdAt = Instant.now();
    }
    public WorkspaceRole(UUID workspaceId, String name, String description, boolean systemRole) {
        this(workspaceId, name, description); this.systemRole = systemRole;
    }
    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isSystemRole() { return systemRole; }
    public Set<Permission> getPermissions() { return permissions; }
    public void setPermissions(Set<Permission> permissions) { this.permissions = permissions; }
}
