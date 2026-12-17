package com.complexinnovators.udgms.approval.service;

import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class ApprovalWorkflowService {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;
    private final WorkspacePermissionService permissions;
    private final FeatureEntitlementService entitlements;

    public ApprovalWorkflowService(JdbcTemplate jdbc, ObjectMapper mapper, WorkspacePermissionService permissions,
                                   FeatureEntitlementService entitlements) {
        this.jdbc = jdbc; this.mapper = mapper; this.permissions = permissions; this.entitlements = entitlements;
    }

    @Transactional
    public Map<String, Object> createWorkflow(UUID workspaceId, UUID userId, JsonNode input) {
        manage(workspaceId, userId);
        String name = input.path("name").asText("").trim();
        if (name.isBlank() || name.length() > 160) bad("Workflow name must be 1 to 160 characters");
        UUID typeId = input.hasNonNull("documentTypeId") ? uuid(input.path("documentTypeId").asText()) : null;
        UUID org = organization(workspaceId);
        if (typeId != null && !jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM document_types WHERE id=? AND organization_id=? AND status='ACTIVE')", Boolean.class, typeId, org)) missing();
        JsonNode stages = input.path("stages");
        if (!stages.isArray() || stages.isEmpty() || stages.size() > 20) bad("Workflow requires 1 to 20 ordered stages");
        boolean creatorCannotApprove = !input.has("creatorCannotApprove") || input.path("creatorCannotApprove").asBoolean(true);
        UUID workflowId = UUID.randomUUID();
        jdbc.update("INSERT INTO approval_workflows(id,organization_id,workspace_id,document_type_id,name,creator_cannot_approve,created_by) VALUES (?,?,?,?,?,?,?)",
                workflowId, org, workspaceId, typeId, name, creatorCannotApprove, userId);
        int order = 1;
        for (JsonNode stage : stages) {
            String stageName = stage.path("name").asText("Stage " + order).trim();
            String rule = stage.path("completionRule").asText("ALL").toUpperCase(Locale.ROOT);
            JsonNode approvers = stage.path("approverIds");
            if (stageName.isBlank() || stageName.length() > 120 || !Set.of("ALL", "ANY").contains(rule)
                    || !approvers.isArray() || approvers.isEmpty() || approvers.size() > 20) bad("Each stage needs a name, ALL/ANY completion rule, and 1 to 20 approvers");
            UUID stageId = UUID.randomUUID();
            jdbc.update("INSERT INTO approval_stages(id,workflow_id,stage_order,name,completion_rule) VALUES (?,?,?,?,?)", stageId, workflowId, order, stageName, rule);
            Set<UUID> unique = new HashSet<>();
            for (JsonNode approver : approvers) {
                UUID approverId = uuid(approver.asText());
                if (!unique.add(approverId)) bad("Stage approvers must be unique");
                permissions.require(workspaceId, approverId, "approval:approve");
                jdbc.update("INSERT INTO approval_stage_approvers(stage_id,approver_id) VALUES (?,?)", stageId, approverId);
            }
            order++;
        }
        return workflow(workspaceId, userId, workflowId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listWorkflows(UUID workspaceId, UUID userId) {
        manage(workspaceId, userId);
        List<UUID> ids = jdbc.query("SELECT id FROM approval_workflows WHERE workspace_id=? ORDER BY name", (rs, n) -> rs.getObject(1, UUID.class), workspaceId);
        return ids.stream().map(id -> workflow(workspaceId, userId, id)).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getWorkflow(UUID workspaceId, UUID userId, UUID id) { manage(workspaceId, userId); return workflow(workspaceId, userId, id); }

    @Transactional
    public Map<String, Object> submit(UUID workspaceId, UUID userId, UUID documentId) {
        permissions.require(workspaceId, userId, "document:update"); entitlements.require(workspaceId, "approval.workflow");
        Map<String, Object> document = lockDocument(workspaceId, documentId);
        String state = String.valueOf(document.get("state"));
        if (!Set.of("GENERATED", "DRAFT", "CHANGES_REQUESTED").contains(state)) conflict("Document cannot be submitted from state " + state);
        UUID typeId = (UUID) document.get("document_type_id"); UUID org = (UUID) document.get("organization_id");
        List<UUID> existing = jdbc.query("SELECT id FROM approval_requests WHERE document_id=? FOR UPDATE", (rs, n) -> rs.getObject(1, UUID.class), documentId);
        UUID requestId; UUID workflowId;
        if (!existing.isEmpty()) {
            requestId = existing.get(0);
            String prior = jdbc.queryForObject("SELECT status FROM approval_requests WHERE id=?", String.class, requestId);
            if (!"CHANGES_REQUESTED".equals(prior)) conflict("Document already has an approval request");
            workflowId = jdbc.queryForObject("SELECT workflow_id FROM approval_requests WHERE id=?", UUID.class, requestId);
            jdbc.update("UPDATE approval_requests SET status='PENDING',current_stage_order=1,submitted_by=?,updated_at=now() WHERE id=?", userId, requestId);
            jdbc.update("UPDATE approval_assignments SET status='PENDING',delegated_by=NULL,updated_at=now() WHERE request_id=?", requestId);
        } else {
            workflowId = selectWorkflow(workspaceId, typeId);
            requestId = UUID.randomUUID();
            jdbc.update("INSERT INTO approval_requests(id,organization_id,workspace_id,workflow_id,document_id,submitted_by,current_stage_order,status) VALUES (?,?,?,?,?,?,1,'PENDING')",
                    requestId, org, workspaceId, workflowId, documentId, userId);
            List<Map<String, Object>> assigned = jdbc.queryForList("""
                    SELECT s.id AS stage_id,s.stage_order,a.approver_id,s.completion_rule,w.creator_cannot_approve
                    FROM approval_stages s JOIN approval_stage_approvers a ON a.stage_id=s.id
                    JOIN approval_workflows w ON w.id=s.workflow_id WHERE s.workflow_id=? ORDER BY s.stage_order
                    """, workflowId);
            for (Map<String, Object> row : assigned) {
                UUID approver = (UUID) row.get("approver_id");
                if (Boolean.TRUE.equals(row.get("creator_cannot_approve")) && approver.equals(document.get("created_by"))) {
                    if ("ALL".equals(row.get("completion_rule"))) conflict("Creator cannot approve this document; remove the creator from every ALL stage");
                    continue;
                }
                jdbc.update("INSERT INTO approval_assignments(id,request_id,stage_id,stage_order,assigned_to) VALUES (?,?,?,?,?)",
                        UUID.randomUUID(), requestId, row.get("stage_id"), row.get("stage_order"), approver);
            }
            List<Integer> stageOrders = jdbc.query("SELECT stage_order FROM approval_stages WHERE workflow_id=? ORDER BY stage_order", (rs, n) -> rs.getInt(1), workflowId);
            for (Integer stageOrder : stageOrders) {
                Integer stageCount = jdbc.queryForObject("SELECT count(*) FROM approval_assignments WHERE request_id=? AND stage_order=?", Integer.class, requestId, stageOrder);
                if (stageCount == null || stageCount == 0) conflict("Stage " + stageOrder + " has no eligible reviewer after excluding the document creator");
            }
            Integer count = jdbc.queryForObject("SELECT count(*) FROM approval_assignments WHERE request_id=? AND stage_order=1", Integer.class, requestId);
            if (count == null || count == 0) conflict("First approval stage has no eligible reviewers");
        }
        jdbc.update("UPDATE documents SET state='APPROVAL_PENDING',version=version+1,updated_at=now() WHERE id=? AND workspace_id=?", documentId, workspaceId);
        return request(workspaceId, requestId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> inbox(UUID workspaceId, UUID userId) {
        approvalAccess(workspaceId, userId);
        return jdbc.queryForList("""
                SELECT r.id AS \"requestId\",r.document_id AS \"documentId\",d.document_number AS \"documentNumber\",
                       r.current_stage_order AS \"stageOrder\",s.name AS \"stageName\",r.submitted_by AS \"submittedBy\",r.created_at AS \"submittedAt\"
                FROM approval_requests r JOIN approval_stages s ON s.workflow_id=r.workflow_id AND s.stage_order=r.current_stage_order
                JOIN approval_assignments a ON a.request_id=r.id AND a.stage_id=s.id AND a.assigned_to=? AND a.status='PENDING'
                JOIN documents d ON d.id=r.document_id
                WHERE r.workspace_id=? AND r.status='PENDING' ORDER BY r.created_at
                """, userId, workspaceId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> detail(UUID workspaceId, UUID userId, UUID requestId) {
        approvalAccess(workspaceId, userId);
        Boolean canView = jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM approval_requests r LEFT JOIN approval_assignments a ON a.request_id=r.id
                WHERE r.id=? AND r.workspace_id=? AND (r.submitted_by=? OR a.assigned_to=?))
                """, Boolean.class, requestId, workspaceId, userId, userId);
        if (!Boolean.TRUE.equals(canView)) missing();
        return request(workspaceId, requestId);
    }

    @Transactional
    public Map<String, Object> action(UUID workspaceId, UUID userId, UUID requestId, String action, UUID delegateTo, String comment) {
        approvalAccess(workspaceId, userId);
        String normalized = action == null ? "" : action.toUpperCase(Locale.ROOT);
        if (!Set.of("APPROVE", "REJECT", "REQUEST_CHANGES", "DELEGATE").contains(normalized)) bad("Unsupported approval action");
        if (comment != null && comment.length() > 2000) bad("Comment exceeds 2,000 characters");
        List<Map<String, Object>> assignments = jdbc.queryForList("""
                SELECT r.id,r.document_id,r.workflow_id,r.current_stage_order,r.status,a.id AS assignment_id,
                       a.stage_id,a.status AS assignment_status,d.created_by,w.creator_cannot_approve,s.completion_rule
                FROM approval_requests r JOIN approval_assignments a ON a.request_id=r.id AND a.stage_order=r.current_stage_order
                JOIN documents d ON d.id=r.document_id JOIN approval_workflows w ON w.id=r.workflow_id
                JOIN approval_stages s ON s.id=a.stage_id
                WHERE r.id=? AND r.workspace_id=? AND a.assigned_to=? FOR UPDATE OF r,a
                """, requestId, workspaceId, userId);
        if (assignments.isEmpty()) missing();
        Map<String, Object> assigned = assignments.get(0);
        if (!"PENDING".equals(assigned.get("status")) || !"PENDING".equals(assigned.get("assignment_status"))) conflict("Approval is no longer pending for this reviewer");
        if (Boolean.TRUE.equals(assigned.get("creator_cannot_approve")) && userId.equals(assigned.get("created_by")) && "APPROVE".equals(normalized))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Document creators cannot approve their own document");
        int stageOrder = ((Number) assigned.get("current_stage_order")).intValue();
        UUID docId = (UUID) assigned.get("document_id");
        if ("DELEGATE".equals(normalized)) {
            if (delegateTo == null || delegateTo.equals(userId)) bad("A different workspace reviewer is required for delegation");
            permissions.require(workspaceId, delegateTo, "approval:approve");
            Boolean alreadyAssigned = jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM approval_assignments WHERE request_id=? AND stage_id=? AND assigned_to=? AND id<>?)",
                    Boolean.class, requestId, assigned.get("stage_id"), delegateTo, assigned.get("assignment_id"));
            if (Boolean.TRUE.equals(alreadyAssigned)) conflict("That reviewer is already assigned to this approval stage");
            int updated = jdbc.update("UPDATE approval_assignments SET assigned_to=?,delegated_by=?,updated_at=now() WHERE id=? AND status='PENDING'", delegateTo, userId, assigned.get("assignment_id"));
            if (updated == 0) conflict("Approval assignment changed; reload and retry");
            actionRow(requestId, stageOrder, userId, normalized, delegateTo, comment);
            return request(workspaceId, requestId);
        }
        String assignmentStatus = switch (normalized) { case "APPROVE" -> "APPROVED"; case "REJECT" -> "REJECTED"; default -> "REQUEST_CHANGES"; };
        jdbc.update("UPDATE approval_assignments SET status=?,updated_at=now() WHERE id=?", assignmentStatus, assigned.get("assignment_id"));
        actionRow(requestId, stageOrder, userId, normalized, null, comment);
        if ("REJECT".equals(normalized) || "REQUEST_CHANGES".equals(normalized)) {
            String requestStatus = "REJECT".equals(normalized) ? "REJECTED" : "CHANGES_REQUESTED";
            String documentState = requestStatus;
            jdbc.update("UPDATE approval_requests SET status=?,updated_at=now() WHERE id=?", requestStatus, requestId);
            jdbc.update("UPDATE documents SET state=?,version=version+1,updated_at=now() WHERE id=?", documentState, docId);
        } else advanceIfComplete(workspaceId, requestId, docId, stageOrder, String.valueOf(assigned.get("completion_rule")));
        return request(workspaceId, requestId);
    }

    private void advanceIfComplete(UUID workspaceId, UUID requestId, UUID docId, int stageOrder, String rule) {
        Integer approved = jdbc.queryForObject("SELECT count(*) FROM approval_assignments WHERE request_id=? AND stage_order=? AND status='APPROVED'", Integer.class, requestId, stageOrder);
        Integer pending = jdbc.queryForObject("SELECT count(*) FROM approval_assignments WHERE request_id=? AND stage_order=? AND status='PENDING'", Integer.class, requestId, stageOrder);
        boolean complete = "ANY".equals(rule) ? approved != null && approved > 0 : pending != null && pending == 0;
        if (!complete) return;
        if ("ANY".equals(rule)) jdbc.update("UPDATE approval_assignments SET status='SKIPPED',updated_at=now() WHERE request_id=? AND stage_order=? AND status='PENDING'", requestId, stageOrder);
        Integer next = jdbc.queryForObject("SELECT min(stage_order) FROM approval_assignments WHERE request_id=? AND stage_order>?", Integer.class, requestId, stageOrder);
        if (next == null) {
            jdbc.update("UPDATE approval_requests SET status='APPROVED',updated_at=now() WHERE id=?", requestId);
            jdbc.update("UPDATE documents SET state='FINALIZED',version=version+1,updated_at=now() WHERE id=?", docId);
        } else jdbc.update("UPDATE approval_requests SET current_stage_order=?,updated_at=now() WHERE id=?", next, requestId);
    }

    private void actionRow(UUID req, int stage, UUID actor, String action, UUID target, String comment) {
        jdbc.update("INSERT INTO approval_actions(id,request_id,stage_order,actor_id,action_code,delegate_to,comment) VALUES (?,?,?,?,?,?,?)",
                UUID.randomUUID(), req, stage, actor, action, target, comment == null ? "" : comment.trim());
    }
    private Map<String, Object> request(UUID workspaceId, UUID id) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT r.id AS \"requestId\",r.document_id AS \"documentId\",r.workflow_id AS \"workflowId\",r.status,
                       r.current_stage_order AS \"currentStageOrder\",r.submitted_by AS \"submittedBy\",r.created_at AS \"createdAt\",r.updated_at AS \"updatedAt\"
                FROM approval_requests r WHERE r.id=? AND r.workspace_id=?
                """, id, workspaceId);
        if (rows.isEmpty()) missing();
        Map<String, Object> result = new LinkedHashMap<>(rows.get(0));
        result.put("assignments", jdbc.queryForList("SELECT stage_order AS \"stageOrder\",assigned_to AS \"assignedTo\",delegated_by AS \"delegatedBy\",status,updated_at AS \"updatedAt\" FROM approval_assignments WHERE request_id=? ORDER BY stage_order,assigned_to", id));
        result.put("actions", jdbc.queryForList("SELECT stage_order AS \"stageOrder\",actor_id AS \"actorId\",action_code AS action,delegate_to AS \"delegateTo\",comment,created_at AS \"createdAt\" FROM approval_actions WHERE request_id=? ORDER BY created_at", id));
        return result;
    }
    private Map<String, Object> workflow(UUID workspaceId, UUID userId, UUID id) {
        Map<String, Object> row = workflowRow(workspaceId, id);
        List<Map<String, Object>> stages = jdbc.queryForList("""
                SELECT s.id,s.stage_order AS \"stageOrder\",s.name,s.completion_rule AS \"completionRule\",
                       COALESCE(array_agg(a.approver_id) FILTER (WHERE a.approver_id IS NOT NULL),ARRAY[]::uuid[]) AS \"approverIds\"
                FROM approval_stages s LEFT JOIN approval_stage_approvers a ON a.stage_id=s.id
                WHERE s.workflow_id=? GROUP BY s.id ORDER BY s.stage_order
                """, id);
        row.put("stages", stages); return row;
    }
    private Map<String, Object> workflowRow(UUID workspaceId, UUID id) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT id,name,document_type_id AS \"documentTypeId\",creator_cannot_approve AS \"creatorCannotApprove\",enabled,created_at AS \"createdAt\" FROM approval_workflows WHERE id=? AND workspace_id=?", id, workspaceId);
        if (rows.isEmpty()) missing(); return new LinkedHashMap<>(rows.get(0));
    }
    private UUID selectWorkflow(UUID workspaceId, UUID typeId) {
        List<UUID> values = jdbc.query("SELECT id FROM approval_workflows WHERE workspace_id=? AND enabled AND (document_type_id=? OR document_type_id IS NULL) ORDER BY (document_type_id IS NULL),created_at DESC LIMIT 1", (rs, n) -> rs.getObject(1, UUID.class), workspaceId, typeId);
        if (values.isEmpty()) conflict("No enabled approval workflow matches this document type"); return values.get(0);
    }
    private Map<String, Object> lockDocument(UUID ws, UUID id) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT id,organization_id,document_type_id,created_by,state FROM documents WHERE id=? AND workspace_id=? FOR UPDATE", id, ws);
        if (rows.isEmpty()) missing(); return rows.get(0);
    }
    private void manage(UUID ws, UUID user) { permissions.require(ws, user, "approval:manage"); entitlements.require(ws, "approval.workflow"); }
    private void approvalAccess(UUID ws, UUID user) { permissions.require(ws, user, "approval:approve"); entitlements.require(ws, "approval.workflow"); }
    private UUID organization(UUID ws) { List<UUID> rows = jdbc.query("SELECT organization_id FROM workspaces WHERE id=?", (rs, n) -> rs.getObject(1, UUID.class), ws); if (rows.isEmpty()) missing(); return rows.get(0); }
    private UUID uuid(String value) { try { return UUID.fromString(value); } catch (Exception ex) { bad("Expected a valid UUID"); return null; } }
    private void bad(String message) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
    private void conflict(String message) { throw new ResponseStatusException(HttpStatus.CONFLICT, message); }
    private void missing() { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Approval resource was not found"); }
}
