package com.complexinnovators.udgms.ai.repository;
import com.complexinnovators.udgms.ai.entity.AiUsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface AiUsageRecordRepository extends JpaRepository<AiUsageRecord,UUID> {}
