package com.complexinnovators.udgms.workspace.repository;

import com.complexinnovators.udgms.workspace.entity.WorkspaceMembership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WorkspaceMembershipRepository extends JpaRepository<WorkspaceMembership, UUID> {
    boolean existsByWorkspace_IdAndUser_Id(UUID workspaceId, UUID userId);
    java.util.Optional<WorkspaceMembership> findByWorkspace_IdAndUser_Id(UUID workspaceId, UUID userId);
    java.util.Optional<WorkspaceMembership> findByWorkspace_IdAndUser_IdAndRole(
            UUID workspaceId, UUID userId, String role);
    long countByWorkspace_IdAndRole(UUID workspaceId, String role);
}
