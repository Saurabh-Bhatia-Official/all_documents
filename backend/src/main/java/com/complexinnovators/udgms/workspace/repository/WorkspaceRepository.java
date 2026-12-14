package com.complexinnovators.udgms.workspace.repository;

import com.complexinnovators.udgms.workspace.entity.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {
    @Query("select w from Workspace w join WorkspaceMembership m on m.workspace = w " +
            "where m.user.id = :userId and w.status = 'ACTIVE' order by w.name")
    List<Workspace> findActiveMembershipsByUserId(@Param("userId") UUID userId);
}
