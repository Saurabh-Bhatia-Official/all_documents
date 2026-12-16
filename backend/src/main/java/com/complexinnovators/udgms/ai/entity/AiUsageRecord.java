package com.complexinnovators.udgms.ai.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="ai_usage_records")
public class AiUsageRecord {
    @Id private UUID id;
    @Column(name="request_id", nullable=false, unique=true) private UUID requestId;
    @Column(name="organization_id", nullable=false) private UUID organizationId;
    @Column(name="input_tokens", nullable=false) private int inputTokens;
    @Column(name="output_tokens", nullable=false) private int outputTokens;
    @Column(name="estimated_cost", nullable=false, precision=12, scale=6) private BigDecimal estimatedCost;
    @Column(name="created_at", nullable=false) private Instant createdAt;
    protected AiUsageRecord() {}
    public AiUsageRecord(UUID request, UUID org, int input, int output, double cost) {
        this.id=UUID.randomUUID(); this.requestId=request; this.organizationId=org; this.inputTokens=input; this.outputTokens=output;
        this.estimatedCost=BigDecimal.valueOf(Math.max(0, cost)); this.createdAt=Instant.now();
    }
}
