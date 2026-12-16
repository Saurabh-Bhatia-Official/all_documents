package com.complexinnovators.udgms.generator.repository;
import com.complexinnovators.udgms.generator.entity.IdempotencyRecord;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;
public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord,UUID>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from IdempotencyRecord r where r.organizationId=:org and r.workspaceId=:workspace and r.idempotencyKey=:key")
 Optional<IdempotencyRecord> lockScoped(@Param("org") UUID org,@Param("workspace") UUID workspace,@Param("key") String key);
 @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<IdempotencyRecord> findByOrganizationIdAndWorkspaceIdAndIdempotencyKey(UUID org,UUID workspace,String idempotencyKey);
 @Modifying @Query(value="insert into idempotency_keys(id,organization_id,workspace_id,idempotency_key,request_hash,created_at,expires_at) values (:id,:org,:workspace,:key,:hash,now(),now()+interval '24 hours') on conflict (organization_id,workspace_id,idempotency_key) do nothing",nativeQuery=true)
 int reserve(@Param("id") UUID id,@Param("org") UUID org,@Param("workspace") UUID workspace,@Param("key") String key,@Param("hash") String hash);
}
