package com.complexinnovators.udgms.ai.service;

import com.complexinnovators.udgms.ai.*;
import com.complexinnovators.udgms.ai.entity.AiGenerationRequest;
import com.complexinnovators.udgms.ai.entity.AiUsageRecord;
import com.complexinnovators.udgms.ai.repository.AiGenerationRequestRepository;
import com.complexinnovators.udgms.ai.repository.AiUsageRecordRepository;
import com.complexinnovators.udgms.organization.repository.OrganizationRepository;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
import com.complexinnovators.udgms.workspace.repository.WorkspaceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class AiOrchestrationService {
    private static final long DAILY_REQUEST_LIMIT = 100;
    private final WorkspaceRepository workspaces;
    private final OrganizationRepository organizations;
    private final WorkspacePermissionService permissions;
    private final FeatureEntitlementService entitlements;
    private final AiProvider provider;
    private final PromptGuard guard;
    private final StructuredOutputValidator validator;
    private final AiGenerationRequestRepository requests;
    private final AiUsageRecordRepository usage;

    public AiOrchestrationService(WorkspaceRepository workspaces, OrganizationRepository organizations,
            WorkspacePermissionService permissions, FeatureEntitlementService entitlements,
            AiProvider provider, PromptGuard guard,
            StructuredOutputValidator validator, AiGenerationRequestRepository requests, AiUsageRecordRepository usage) {
        this.workspaces=workspaces; this.organizations=organizations; this.permissions=permissions;
        this.entitlements=entitlements; this.provider=provider;
        this.guard=guard; this.validator=validator; this.requests=requests; this.usage=usage;
    }

    public Map<String,Object> generate(UUID workspaceId, UUID userId, AiOperation operation, String instruction, Map<String,Object> input) {
        permissions.require(workspaceId,userId,"ai:use");
        entitlements.require(workspaceId,"ai.assist");
        var workspace=workspaces.findById(workspaceId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Workspace was not found"));
        var org=workspace.getOrganization();
        if(!org.isAiEnabled()) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"AI assistance is disabled for this organization");
        if(requests.countByOrganizationIdAndCreatedAtAfter(org.getId(),Instant.now().truncatedTo(ChronoUnit.DAYS))>=DAILY_REQUEST_LIMIT)
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Organization daily AI request limit reached");
        String safeInstruction=guard.instruction(instruction);
        Map<String,Object> safeInput=guard.minimize(input);
        var record=requests.save(new AiGenerationRequest(org.getId(),workspaceId,userId,operation,provider.name(),"STARTED"));
        AiProvider.AiResult result;
        Map<String,Object> output;
        try {
            result=provider.generate(operation,safeInstruction,safeInput);
            output=validator.validate(result.output());
        } catch (RuntimeException ex) {
            record.setStatus("FAILED"); requests.save(record); throw ex;
        }
        record.setStatus("SUCCEEDED"); requests.save(record);
        usage.save(new AiUsageRecord(record.getId(),org.getId(),result.inputTokens(),result.outputTokens(),result.estimatedCost()));
        return Map.of("requestId",record.getId(),"operation",operation,"suggestion",output,"reviewRequired",true,"finalized",false);
    }

    public List<Map<String,Object>> usage(UUID workspaceId, UUID userId) {
        permissions.require(workspaceId,userId,"ai:use");
        entitlements.require(workspaceId,"ai.assist");
        var org=workspaces.findById(workspaceId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Workspace was not found")).getOrganization();
        return requests.findTop100ByOrganizationIdOrderByCreatedAtDesc(org.getId()).stream()
                .map(r->Map.<String,Object>of("id",r.getId(),"operation",r.getOperation(),"provider",r.getProvider(),"status",r.getStatus(),"createdAt",r.getCreatedAt())).toList();
    }

    public Map<String,Object> setEnabled(UUID workspaceId, UUID userId, boolean enabled) {
        permissions.require(workspaceId,userId,"ai:configure");
        entitlements.require(workspaceId,"ai.assist");
        var org=workspaces.findById(workspaceId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Workspace was not found")).getOrganization();
        org.setAiEnabled(enabled); organizations.save(org);
        return Map.of("enabled",org.isAiEnabled());
    }
}
