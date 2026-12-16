package com.complexinnovators.udgms.ai.repository;
import com.complexinnovators.udgms.ai.entity.AiGenerationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public interface AiGenerationRequestRepository extends JpaRepository<AiGenerationRequest,UUID> {
    List<AiGenerationRequest> findTop100ByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    long countByOrganizationIdAndCreatedAtAfter(UUID organizationId, Instant since);
}
