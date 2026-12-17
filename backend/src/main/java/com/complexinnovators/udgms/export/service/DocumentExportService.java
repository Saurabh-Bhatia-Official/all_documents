package com.complexinnovators.udgms.export.service;

import com.complexinnovators.udgms.generator.entity.GeneratedDocumentVersion;
import com.complexinnovators.udgms.generator.repository.GeneratedDocumentVersionRepository;
import com.complexinnovators.udgms.renderer.service.HtmlDocumentRenderer;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class DocumentExportService {
    private static final int MAX_EXPORT_BYTES = 5_000_000;
    private final JdbcTemplate jdbc;
    private final GeneratedDocumentVersionRepository versions;
    private final HtmlDocumentRenderer renderer;
    private final WorkspacePermissionService permissions;
    private final FeatureEntitlementService entitlements;
    private final ObjectMapper mapper;

    public DocumentExportService(JdbcTemplate jdbc, GeneratedDocumentVersionRepository versions, HtmlDocumentRenderer renderer,
                                 WorkspacePermissionService permissions, FeatureEntitlementService entitlements, ObjectMapper mapper) {
        this.jdbc = jdbc; this.versions = versions; this.renderer = renderer; this.permissions = permissions;
        this.entitlements = entitlements; this.mapper = mapper;
    }

    @Transactional
    public Map<String, Object> create(UUID workspaceId, UUID userId, UUID documentId, JsonNode input) {
        permissions.require(workspaceId, userId, "export:run"); entitlements.require(workspaceId, "export.advanced");
        String format = input.path("format").asText("HTML").toUpperCase(Locale.ROOT);
        if (!"HTML".equals(format)) bad("This initial export slice supports HTML only");
        Map<String, Object> settings = printSettings(input.path("printSettings"));
        List<Map<String, Object>> documents = jdbc.queryForList("SELECT id,organization_id,document_number,language FROM documents WHERE id=? AND workspace_id=?", documentId, workspaceId);
        if (documents.isEmpty()) missing();
        Map<String, Object> document = documents.get(0);
        GeneratedDocumentVersion version = versions.findTopByDocumentIdOrderByVersionNoDesc(documentId).orElseThrow(DocumentExportService::notFound);
        String html = applyPrintSettings(renderer.render(version.getContent(), String.valueOf(document.get("language"))), settings);
        byte[] content = html.getBytes(StandardCharsets.UTF_8);
        if (content.length > MAX_EXPORT_BYTES) bad("Rendered HTML export exceeds the 5 MB limit");
        UUID exportId = UUID.randomUUID(); UUID fileId = UUID.randomUUID();
        String filenameBase = document.get("document_number") == null ? documentId.toString() : String.valueOf(document.get("document_number"));
        String filename = filenameBase.replaceAll("[^A-Za-z0-9._-]", "_") + ".html";
        String settingsJson;
        try { settingsJson = mapper.writeValueAsString(settings); } catch (Exception ex) { throw new IllegalStateException("Could not serialize export settings", ex); }
        jdbc.update("INSERT INTO export_jobs(id,organization_id,workspace_id,document_id,document_version_no,content_hash,format,print_settings,status,requested_by) VALUES (?,?,?,?,?,?,?,?::jsonb,'SUCCEEDED',?)",
                exportId, document.get("organization_id"), workspaceId, documentId, version.getVersionNo(), version.getContentHash(), format, settingsJson, userId);
        jdbc.update("INSERT INTO export_files(id,export_job_id,file_name,media_type,content,file_size) VALUES (?,?,?,?,?,?)",
                fileId, exportId, filename, "text/html; charset=utf-8", content, content.length);
        return get(workspaceId, userId, exportId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> history(UUID workspaceId, UUID userId, UUID documentId) {
        documentRead(workspaceId, userId);
        if (!Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM documents WHERE id=? AND workspace_id=?)", Boolean.class, documentId, workspaceId))) missing();
        entitlements.require(workspaceId, "export.advanced");
        return jdbc.queryForList("""
                SELECT j.id AS "exportId",j.document_version_no AS "documentVersion",j.content_hash AS "contentHash",
                       j.format,j.print_settings AS "printSettings",j.status,f.file_name AS "fileName",f.file_size AS "fileSize",j.created_at AS "createdAt"
                FROM export_jobs j JOIN export_files f ON f.export_job_id=j.id
                WHERE j.workspace_id=? AND j.document_id=? ORDER BY j.created_at DESC
                """, workspaceId, documentId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(UUID workspaceId, UUID userId, UUID exportId) {
        documentRead(workspaceId, userId); entitlements.require(workspaceId, "export.advanced");
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT j.id AS "exportId",j.document_id AS "documentId",j.document_version_no AS "documentVersion",j.content_hash AS "contentHash",
                       j.format,j.print_settings AS "printSettings",j.status,f.file_name AS "fileName",f.media_type AS "mediaType",f.file_size AS "fileSize",j.created_at AS "createdAt"
                FROM export_jobs j JOIN export_files f ON f.export_job_id=j.id WHERE j.id=? AND j.workspace_id=?
                """, exportId, workspaceId);
        if (rows.isEmpty()) missing(); return new LinkedHashMap<>(rows.get(0));
    }

    @Transactional(readOnly = true)
    public ExportFile download(UUID workspaceId, UUID userId, UUID exportId) {
        documentRead(workspaceId, userId); entitlements.require(workspaceId, "export.advanced");
        List<ExportFile> rows = jdbc.query("""
                SELECT f.file_name,f.media_type,f.content FROM export_files f JOIN export_jobs j ON j.id=f.export_job_id
                WHERE j.id=? AND j.workspace_id=?
                """, (rs, n) -> new ExportFile(rs.getString("file_name"), rs.getString("media_type"), rs.getBytes("content")), exportId, workspaceId);
        if (rows.isEmpty()) missing(); return rows.get(0);
    }

    @Transactional(readOnly = true)
    public String preview(UUID workspaceId, UUID userId, UUID exportId) {
        return new String(download(workspaceId, userId, exportId).content(), StandardCharsets.UTF_8);
    }

    private Map<String, Object> printSettings(JsonNode node) {
        String pageSize = node.path("pageSize").asText("A4").toUpperCase(Locale.ROOT);
        String orientation = node.path("orientation").asText("PORTRAIT").toUpperCase(Locale.ROOT);
        if (!Set.of("A4", "LETTER", "LEGAL").contains(pageSize)) bad("pageSize must be A4, LETTER, or LEGAL");
        if (!Set.of("PORTRAIT", "LANDSCAPE").contains(orientation)) bad("orientation must be PORTRAIT or LANDSCAPE");
        double margin = node.path("marginInches").asDouble(0.75);
        if (!Double.isFinite(margin) || margin < 0.25 || margin > 2.0) bad("marginInches must be between 0.25 and 2");
        return Map.of("pageSize", pageSize, "orientation", orientation, "marginInches", margin);
    }

    private String applyPrintSettings(String html, Map<String, Object> settings) {
        String css = "@page{size:" + settings.get("pageSize") + " " + String.valueOf(settings.get("orientation")).toLowerCase(Locale.ROOT)
                + ";margin:" + settings.get("marginInches") + "in}";
        return html.replace("<style>", "<style>" + css);
    }
    private void documentRead(UUID workspaceId, UUID userId) { permissions.require(workspaceId, userId, "document:read"); }
    private static RuntimeException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "Document version was not found"); }
    private void bad(String message) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
    private void missing() { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Export was not found"); }

    public record ExportFile(String fileName, String mediaType, byte[] content) { }
}
