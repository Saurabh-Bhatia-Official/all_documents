package com.complexinnovators.udgms.user.repository;

import com.complexinnovators.udgms.user.entity.WorkspaceInvitation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;

public interface WorkspaceInvitationRepository extends JpaRepository<WorkspaceInvitation, UUID> {
    boolean existsByWorkspaceIdAndEmailNormalizedAndAcceptedAtIsNullAndExpiresAtAfter(
            UUID workspaceId, String emailNormalized, java.time.Instant now);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from WorkspaceInvitation i where i.tokenHash = :hash")
    Optional<WorkspaceInvitation> findByTokenHashForUpdate(@Param("hash") String hash);
}
