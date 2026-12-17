package com.complexinnovators.udgms.signature.service;

import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class SignatureService {
    private final JdbcTemplate jdbc;
    private final WorkspacePermissionService permissions;
    private final FeatureEntitlementService entitlements;

    public SignatureService(JdbcTemplate jdbc, WorkspacePermissionService permissions, FeatureEntitlementService entitlements) {
        this.jdbc = jdbc; this.permissions = permissions; this.entitlements = entitlements;
    }

    @Transactional
    public Map<String, Object> createRequest(UUID workspaceId, UUID userId, UUID documentId, JsonNode input) {
        permissions.require(workspaceId, userId, "signature:request");
        String level = input.path("level").asText("ELECTRONIC").toUpperCase(Locale.ROOT);
        if (!Set.of("CAPTURED_IMAGE", "ELECTRONIC").contains(level)) bad("Signature level must be CAPTURED_IMAGE or ELECTRONIC");
        entitlements.require(workspaceId, "signature." + ("CAPTURED_IMAGE".equals(level) ? "capture" : "electronic"));
        String consent = input.path("consentStatement").asText("").trim();
        if (consent.isBlank() || consent.length() > 2000) bad("A consent statement of 1 to 2,000 characters is required");
        JsonNode signers = input.path("signerIds");
        if (!signers.isArray() || signers.isEmpty() || signers.size() > 20) bad("Provide 1 to 20 signers");
        boolean ordered = !input.has("signingOrdered") || input.path("signingOrdered").asBoolean(true);

        List<Map<String, Object>> documents = jdbc.queryForList("SELECT id,organization_id,state FROM documents WHERE id=? AND workspace_id=? FOR UPDATE", documentId, workspaceId);
        if (documents.isEmpty()) missing();
        Map<String, Object> document = documents.get(0);
        if (!"FINALIZED".equals(document.get("state"))) conflict("Only finalized documents can be signed");
        Map<String, Object> latest = jdbc.queryForMap("SELECT version_no,content_hash FROM document_versions WHERE document_id=? ORDER BY version_no DESC LIMIT 1", documentId);
        int versionNo = ((Number) latest.get("version_no")).intValue();
        String hash = String.valueOf(latest.get("content_hash")).trim();
        UUID requestId = UUID.randomUUID();
        jdbc.update("INSERT INTO signature_requests(id,organization_id,workspace_id,document_id,document_version_no,content_hash,signature_level,consent_statement,signing_ordered,status,requested_by) VALUES (?,?,?,?,?,?,?,?,?,'PENDING',?)",
                requestId, document.get("organization_id"), workspaceId, documentId, versionNo, hash, level, consent, ordered, userId);
        Set<UUID> unique = new HashSet<>();
        int order = 1;
        for (JsonNode signerNode : signers) {
            UUID signerId = uuid(signerNode.asText());
            if (!unique.add(signerId)) bad("Signers must be unique");
            permissions.require(workspaceId, signerId, "signature:sign");
            jdbc.update("INSERT INTO signature_evidence(id,request_id,signer_id,signer_order) VALUES (?,?,?,?)",
                    UUID.randomUUID(), requestId, signerId, order++);
        }
        jdbc.update("UPDATE documents SET state='SIGNATURE_PENDING',version=version+1,updated_at=now() WHERE id=?", documentId);
        return detail(workspaceId, userId, requestId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> inbox(UUID workspaceId, UUID userId) {
        access(workspaceId, userId);
        return jdbc.queryForList("""
                SELECT r.id AS "requestId",r.document_id AS "documentId",d.document_number AS "documentNumber",
                       r.signature_level AS level,r.status,e.signer_order AS "signerOrder",r.created_at AS "requestedAt"
                FROM signature_requests r JOIN signature_evidence e ON e.request_id=r.id
                JOIN documents d ON d.id=r.document_id
                WHERE r.workspace_id=? AND r.status='PENDING' AND e.signer_id=? AND e.status='PENDING'
                  AND (NOT r.signing_ordered OR e.signer_order=(SELECT min(e2.signer_order) FROM signature_evidence e2 WHERE e2.request_id=r.id AND e2.status='PENDING'))
                ORDER BY r.created_at
                """, workspaceId, userId);
    }

    @Transactional
    public Map<String, Object> sign(UUID workspaceId, UUID userId, UUID requestId, JsonNode input) {
        permissions.require(workspaceId, userId, "signature:sign");
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT r.id,r.document_id,r.document_version_no,r.content_hash,r.signature_level,r.consent_statement,r.signing_ordered,r.status,
                       e.id AS evidence_id,e.signer_order,e.status AS evidence_status,d.state AS document_state
                FROM signature_requests r JOIN signature_evidence e ON e.request_id=r.id
                JOIN documents d ON d.id=r.document_id
                WHERE r.id=? AND r.workspace_id=? AND e.signer_id=? FOR UPDATE OF r,e,d
                """, requestId, workspaceId, userId);
        if (rows.isEmpty()) missing();
        Map<String, Object> row = rows.get(0);
        if (!"PENDING".equals(row.get("status")) || !"PENDING".equals(row.get("evidence_status")) || !"SIGNATURE_PENDING".equals(row.get("document_state"))) conflict("Signature request is no longer pending for this signer");
        if (Boolean.TRUE.equals(row.get("signing_ordered"))) {
            Integer first = jdbc.queryForObject("SELECT min(signer_order) FROM signature_evidence WHERE request_id=? AND status='PENDING'", Integer.class, requestId);
            if (first == null || first != ((Number) row.get("signer_order")).intValue()) conflict("A previous signer must sign first");
        }
        String acceptedConsent = input.path("consentStatement").asText("").trim();
        if (!Boolean.TRUE.equals(input.path("consentAccepted").asBoolean(false)) || !acceptedConsent.equals(row.get("consent_statement")))
            bad("Explicitly accept the exact consent statement before signing");
        byte[] image = null;
        String imageBase64 = input.path("signatureImageBase64").asText("");
        if (!imageBase64.isBlank()) image = decodeImage(imageBase64);
        if ("CAPTURED_IMAGE".equals(row.get("signature_level")) && image == null) bad("A handwritten signature image is required for this request");

        Map<String, Object> latest = jdbc.queryForMap("SELECT version_no,content_hash FROM document_versions WHERE document_id=? ORDER BY version_no DESC LIMIT 1", row.get("document_id"));
        String expectedHash = String.valueOf(row.get("content_hash")).trim();
        if (((Number) latest.get("version_no")).intValue() != ((Number) row.get("document_version_no")).intValue()
                || !expectedHash.equals(String.valueOf(latest.get("content_hash")).trim())) {
            jdbc.update("UPDATE signature_requests SET status='VOIDED',updated_at=now() WHERE id=?", requestId);
            jdbc.update("UPDATE signature_evidence SET status='SKIPPED' WHERE request_id=? AND status='PENDING'", requestId);
            jdbc.update("UPDATE documents SET state='FINALIZED',version=version+1,updated_at=now() WHERE id=?", row.get("document_id"));
            return detail(workspaceId, userId, requestId);
        }
        jdbc.update("UPDATE signature_evidence SET status='SIGNED',consent_text=?,signature_image=?,signed_content_hash=?,signed_at=now() WHERE id=?",
                acceptedConsent, image, expectedHash, row.get("evidence_id"));
        Integer pending = jdbc.queryForObject("SELECT count(*) FROM signature_evidence WHERE request_id=? AND status='PENDING'", Integer.class, requestId);
        if (pending == null || pending == 0) {
            jdbc.update("UPDATE signature_requests SET status='SIGNED',updated_at=now() WHERE id=?", requestId);
            jdbc.update("UPDATE documents SET state='SIGNED',version=version+1,updated_at=now() WHERE id=?", row.get("document_id"));
        }
        return detail(workspaceId, userId, requestId);
    }

    @Transactional
    public Map<String, Object> decline(UUID workspaceId, UUID userId, UUID requestId, String reason) {
        permissions.require(workspaceId, userId, "signature:sign");
        if (reason == null || reason.isBlank() || reason.length() > 2000) bad("A decline reason of 1 to 2,000 characters is required");
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT r.document_id,r.status,e.id AS evidence_id,e.status AS evidence_status FROM signature_requests r JOIN signature_evidence e ON e.request_id=r.id WHERE r.id=? AND r.workspace_id=? AND e.signer_id=? FOR UPDATE OF r,e", requestId, workspaceId, userId);
        if (rows.isEmpty()) missing();
        Map<String, Object> row = rows.get(0);
        if (!"PENDING".equals(row.get("status")) || !"PENDING".equals(row.get("evidence_status"))) conflict("Signature request is no longer pending for this signer");
        jdbc.update("UPDATE signature_evidence SET status='DECLINED',consent_text=? WHERE id=?", "DECLINED: " + reason.trim(), row.get("evidence_id"));
        jdbc.update("UPDATE signature_evidence SET status='SKIPPED' WHERE request_id=? AND status='PENDING'", requestId);
        jdbc.update("UPDATE signature_requests SET status='DECLINED',updated_at=now() WHERE id=?", requestId);
        jdbc.update("UPDATE documents SET state='FINALIZED',version=version+1,updated_at=now() WHERE id=?", row.get("document_id"));
        return detail(workspaceId, userId, requestId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> detail(UUID workspaceId, UUID userId, UUID requestId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT id AS \"requestId\",document_id AS \"documentId\",document_version_no AS \"documentVersion\",content_hash AS \"contentHash\",signature_level AS level,consent_statement AS \"consentStatement\",signing_ordered AS \"signingOrdered\",status,requested_by AS \"requestedBy\",created_at AS \"createdAt\",updated_at AS \"updatedAt\" FROM signature_requests WHERE id=? AND workspace_id=? AND (requested_by=? OR EXISTS(SELECT 1 FROM signature_evidence WHERE request_id=? AND signer_id=?))", requestId, workspaceId, userId, requestId, userId);
        if (rows.isEmpty()) missing();
        Map<String, Object> row = rows.get(0);
        boolean requester = userId.equals(row.get("requestedBy"));
        permissions.require(workspaceId, userId, requester ? "signature:request" : "signature:sign");
        String level = String.valueOf(row.get("level"));
        entitlements.require(workspaceId, "signature." + ("CAPTURED_IMAGE".equals(level) ? "capture" : "electronic"));
        Map<String, Object> result = new LinkedHashMap<>(rows.get(0));
        result.put("signers", jdbc.queryForList("SELECT signer_id AS \"signerId\",signer_order AS \"signerOrder\",status,consent_text AS \"consentEvidence\",signed_content_hash AS \"signedContentHash\",signed_at AS \"signedAt\" FROM signature_evidence WHERE request_id=? ORDER BY signer_order", requestId));
        return result;
    }

    private byte[] decodeImage(String encoded) {
        if (encoded.length() > 1_400_000) bad("Signature image exceeds the 1 MB limit");
        try {
            byte[] bytes = Base64.getDecoder().decode(encoded);
            boolean png = bytes.length >= 8 && bytes[0] == (byte) 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G';
            boolean jpeg = bytes.length >= 3 && bytes[0] == (byte) 0xff && bytes[1] == (byte) 0xd8 && bytes[2] == (byte) 0xff;
            boolean webp = bytes.length >= 12 && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F' && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
            if (bytes.length == 0 || bytes.length > 1_000_000 || !(png || jpeg || webp)) bad("Signature image must be PNG, JPEG, or WebP and no larger than 1 MB");
            return bytes;
        } catch (IllegalArgumentException ex) { bad("Signature image must be valid base64 PNG, JPEG, or WebP"); return null; }
    }
    private void access(UUID ws, UUID user) {
        permissions.require(ws, user, "signature:sign");
        if (!entitlements.has(ws, "signature.capture") && !entitlements.has(ws, "signature.electronic")) entitlements.require(ws, "signature.electronic");
    }
    private UUID uuid(String value) { try { return UUID.fromString(value); } catch (Exception ex) { bad("Expected a valid signer UUID"); return null; } }
    private void bad(String message) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
    private void conflict(String message) { throw new ResponseStatusException(HttpStatus.CONFLICT, message); }
    private void missing() { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Signature request was not found"); }
}
