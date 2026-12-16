package com.complexinnovators.udgms.generator.repository;
import com.complexinnovators.udgms.generator.entity.GenerationJob;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;
public interface GenerationJobRepository extends JpaRepository<GenerationJob,UUID>{
 Optional<GenerationJob> findByIdAndOrganizationIdAndWorkspaceId(UUID id,UUID org,UUID workspace);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select j from GenerationJob j where j.id=:id and j.organizationId=:org and j.workspaceId=:workspace")
 Optional<GenerationJob> lockByIdAndScope(@Param("id") UUID id,@Param("org") UUID org,@Param("workspace") UUID workspace);
}
