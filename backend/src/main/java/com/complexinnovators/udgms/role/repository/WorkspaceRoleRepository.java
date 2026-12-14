package com.complexinnovators.udgms.role.repository;

import com.complexinnovators.udgms.role.entity.WorkspaceRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface WorkspaceRoleRepository extends JpaRepository<WorkspaceRole, UUID> {
    List<WorkspaceRole> findAllByWorkspaceIdOrderByName(UUID workspaceId);
    Optional<WorkspaceRole> findByWorkspaceIdAndName(UUID workspaceId, String name);
    boolean existsByWorkspaceIdAndName(UUID workspaceId, String name);
}
