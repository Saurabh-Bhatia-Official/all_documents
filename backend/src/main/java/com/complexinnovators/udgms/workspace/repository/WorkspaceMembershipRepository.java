package com.complexinnovators.udgms.workspace.repository;

import com.complexinnovators.udgms.workspace.entity.WorkspaceMembership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

import java.util.UUID;

public interface WorkspaceMembershipRepository extends JpaRepository<WorkspaceMembership, UUID> {
    boolean existsByWorkspace_IdAndUser_Id(UUID workspaceId, UUID userId);
    java.util.Optional<WorkspaceMembership> findByWorkspace_IdAndUser_Id(UUID workspaceId, UUID userId);
    java.util.Optional<WorkspaceMembership> findByWorkspace_IdAndUser_IdAndRole(
            UUID workspaceId, UUID userId, String role);
    long countByWorkspace_IdAndRole(UUID workspaceId, String role);
    List<com.complexinnovators.udgms.workspace.entity.WorkspaceMembership> findAllByUser_Id(UUID userId);
    @Query("select m from WorkspaceMembership m join fetch m.user where m.workspace.id = :workspaceId " +
            "and (:query is null or lower(m.user.email) like lower(concat('%', :query, '%')) " +
            "or lower(m.user.fullName) like lower(concat('%', :query, '%'))) order by m.joinedAt")
    List<com.complexinnovators.udgms.workspace.entity.WorkspaceMembership> searchMembers(
            @Param("workspaceId") UUID workspaceId, @Param("query") String query);
}
