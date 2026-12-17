package com.complexinnovators.udgms.bulkgeneration.service;

import com.complexinnovators.udgms.generator.dto.GenerateDocumentRequest;
import com.complexinnovators.udgms.generator.service.GenerationService;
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
import java.io.ByteArrayOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
public class BulkGenerationService {
    private static final int MAX_BYTES = 5 * 1024 * 1024;
    private static final int MAX_ROWS = 1000;
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;
    private final WorkspacePermissionService permissions;
    private final FeatureEntitlementService entitlements;
    private final GenerationService generation;

    public BulkGenerationService(JdbcTemplate jdbc, ObjectMapper mapper, WorkspacePermissionService permissions,
                                 FeatureEntitlementService entitlements, GenerationService generation) {
        this.jdbc = jdbc; this.mapper = mapper; this.permissions = permissions;
        this.entitlements = entitlements; this.generation = generation;
    }

    @Transactional
    public Map<String, Object> upload(UUID workspaceId, UUID userId, UUID documentTypeId, UUID templateId, String filename, byte[] csv) {
        access(workspaceId, userId, "bulk:run");
        Boolean accessible = jdbc.queryForObject("""
                SELECT EXISTS (
                  SELECT 1 FROM workspaces w
                  JOIN document_types d ON d.id=? AND d.organization_id=w.organization_id AND d.status='ACTIVE'
                  JOIN templates t ON t.id=? AND t.organization_id=w.organization_id AND t.document_type_id=d.id AND t.status='PUBLISHED'
                  WHERE w.id=? AND (t.scope='ORG' OR t.workspace_id=? AND (t.scope='WORKSPACE' OR t.owner_id=?))
                )
                """, Boolean.class, documentTypeId, templateId, workspaceId, workspaceId, userId);
        if (!Boolean.TRUE.equals(accessible)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Active document type or published template was not found in this workspace");
        if (csv == null || csv.length == 0 || csv.length > MAX_BYTES)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File must be between 1 byte and 5 MB");
        String lowerName = filename == null ? "" : filename.toLowerCase(Locale.ROOT);
        if (!lowerName.endsWith(".csv") && !lowerName.endsWith(".xlsx"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload a .csv or .xlsx file");
        List<List<String>> table = lowerName.endsWith(".xlsx") ? parseXlsx(csv) : parse(new String(csv, StandardCharsets.UTF_8));
        if (!table.isEmpty() && !table.get(0).isEmpty()) table.get(0).set(0, table.get(0).get(0).replace("\uFEFF", ""));
        if (table.size() < 2 || table.size() - 1 > MAX_ROWS)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File must contain a header and 1 to 1000 data rows");
        List<String> headers = table.get(0);
        if (headers.isEmpty() || headers.stream().anyMatch(String::isBlank) || new HashSet<>(headers).size() != headers.size())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CSV headers must be non-empty and unique");
        UUID jobId = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO bulk_jobs(id,organization_id,workspace_id,document_type_id,template_id,created_by,status,total_rows)
                SELECT ?,w.organization_id,?,?,?,?, 'MAPPING_REQUIRED',? FROM workspaces w WHERE w.id=?
                """, jobId, workspaceId, documentTypeId, templateId, userId, table.size() - 1, workspaceId);
        for (int i = 1; i < table.size(); i++) {
            List<String> cells = table.get(i);
            if (cells.size() != headers.size()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CSV row " + (i + 1) + " has a different number of columns");
            Map<String, String> raw = new LinkedHashMap<>();
            for (int c = 0; c < headers.size(); c++) raw.put(headers.get(c), cells.get(c));
            jdbc.update("INSERT INTO bulk_job_records(id,job_id,row_number,raw_data,status) VALUES (?,?,?,?::jsonb,'PENDING')",
                    UUID.randomUUID(), jobId, i + 1, json(raw));
        }
        return Map.of("jobId", jobId, "status", "MAPPING_REQUIRED", "headers", headers, "totalRows", table.size() - 1);
    }

    @Transactional
    public Map<String, Object> mapping(UUID workspaceId, UUID userId, UUID jobId, Map<String, String> mapping, String duplicatePolicy) {
        access(workspaceId, userId, "bulk:run");
        Map<String, Object> job = job(workspaceId, jobId);
        if (!"MAPPING_REQUIRED".equals(job.get("status"))) throw new ResponseStatusException(HttpStatus.CONFLICT, "Column mapping can only be set before the job starts");
        String policy = duplicatePolicy == null ? "SKIP" : duplicatePolicy.toUpperCase(Locale.ROOT);
        if (!Set.of("SKIP", "OVERWRITE", "FAIL").contains(policy)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "duplicatePolicy must be SKIP, OVERWRITE, or FAIL");
        List<String> headers = jdbc.queryForList("SELECT jsonb_object_keys(raw_data) FROM bulk_job_records WHERE job_id=? ORDER BY row_number LIMIT 1", String.class, jobId);
        if (mapping == null || mapping.isEmpty() || !headers.containsAll(mapping.keySet()) || new HashSet<>(mapping.values()).size() != mapping.size()
                || mapping.values().stream().anyMatch(v -> v == null || !v.matches("[A-Za-z_][A-Za-z0-9_.-]{0,99}")))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mapping must use uploaded CSV headers and valid field names");
        jdbc.update("UPDATE bulk_jobs SET mapping=?::jsonb,status='READY',updated_at=now() WHERE id=?", json(mapping), jobId);
        jdbc.update("""
                UPDATE bulk_job_records r SET mapped_values=(SELECT jsonb_object_agg(m.value,r.raw_data->m.key) FROM jsonb_each_text(?::jsonb) m),updated_at=now()
                WHERE r.job_id=?
                """, json(mapping), jobId);
        jdbc.update("UPDATE bulk_jobs SET duplicate_policy=? WHERE id=?", policy, jobId);
        Map<String, List<Integer>> groups = new HashMap<>();
        for (Map<String, Object> row : jdbc.queryForList("SELECT row_number,mapped_values::text AS mapped_json FROM bulk_job_records WHERE job_id=? ORDER BY row_number", jobId))
            groups.computeIfAbsent(String.valueOf(row.get("mapped_json")), ignored -> new ArrayList<>()).add(((Number) row.get("row_number")).intValue());
        int skipped = 0, failed = 0;
        for (List<Integer> group : groups.values()) {
            if (group.size() < 2) continue;
            if ("FAIL".equals(policy)) {
                for (Integer rowNumber : group) { jdbc.update("UPDATE bulk_job_records SET status='FAILED',error_message='Duplicate mapped row',updated_at=now() WHERE job_id=? AND row_number=?", jobId, rowNumber); failed++; }
            } else {
                int keepIndex = "OVERWRITE".equals(policy) ? group.size() - 1 : 0;
                for (int i = 0; i < group.size(); i++) if (i != keepIndex) { jdbc.update("UPDATE bulk_job_records SET status='SKIPPED',error_message='Duplicate mapped row',updated_at=now() WHERE job_id=? AND row_number=?", jobId, group.get(i)); skipped++; }
            }
        }
        if (failed + skipped > 0) jdbc.update("UPDATE bulk_jobs SET completed_rows=?,failed_rows=? WHERE id=?", failed + skipped, failed, jobId);
        return Map.of("jobId", jobId, "status", "READY", "mapping", mapping, "duplicatePolicy", policy, "duplicateRowsSkipped", skipped, "duplicateRowsFailed", failed);
    }

    public Map<String, Object> start(UUID workspaceId, UUID userId, UUID jobId) {
        access(workspaceId, userId, "bulk:run");
        Map<String, Object> job = job(workspaceId, jobId);
        if (!"READY".equals(job.get("status"))) throw new ResponseStatusException(HttpStatus.CONFLICT, "Set a column mapping before starting");
        int changed = jdbc.update("UPDATE bulk_jobs SET status='RUNNING',updated_at=now() WHERE id=? AND status='READY'", jobId);
        if (changed != 1) throw new ResponseStatusException(HttpStatus.CONFLICT, "Bulk job is already running");
        CompletableFuture.runAsync(() -> process(workspaceId, userId, jobId));
        return Map.of("jobId", jobId, "status", "RUNNING", "totalRows", job.get("total_rows"));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(UUID workspaceId, UUID userId, UUID jobId) {
        access(workspaceId, userId, "bulk:run");
        Map<String, Object> result = job(workspaceId, jobId);
        result.put("records", jdbc.queryForList("SELECT row_number,status,error_message,generated_document_id FROM bulk_job_records WHERE job_id=? ORDER BY row_number", jobId));
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> preview(UUID workspaceId, UUID userId, UUID jobId) {
        access(workspaceId, userId, "bulk:run");
        Map<String, Object> job = job(workspaceId, jobId);
        if (!"READY".equals(job.get("status"))) throw new ResponseStatusException(HttpStatus.CONFLICT, "Preview is available after column mapping and before processing");
        UUID typeId = (UUID) job.get("document_type_id"), templateId = (UUID) job.get("template_id");
        List<Map<String, Object>> preview = new ArrayList<>();
        for (Map<String, Object> row : jdbc.queryForList("SELECT row_number,mapped_values FROM bulk_job_records WHERE job_id=? ORDER BY row_number LIMIT 100", jobId)) {
            try {
                JsonNode values = mapper.readTree(String.valueOf(row.get("mapped_values")));
                var validation = generation.validate(workspaceId, userId,
                        new GenerateDocumentRequest(typeId, templateId, null, "en", List.of(), values));
                preview.add(Map.of("rowNumber", row.get("row_number"), "valid", validation.get("valid"),
                        "errors", validation.get("errors"), "calculatedValues", validation.get("calculatedValues")));
            } catch (Exception ex) {
                preview.add(Map.of("rowNumber", row.get("row_number"), "valid", false, "errors", List.of(ex.getMessage() == null ? "Row validation failed" : ex.getMessage())));
            }
        }
        return Map.of("jobId", jobId, "previewLimit", 100, "rows", preview);
    }

    @Transactional
    public Map<String, Object> retryFailed(UUID workspaceId, UUID userId, UUID jobId) {
        access(workspaceId, userId, "bulk:run");
        Map<String, Object> job = job(workspaceId, jobId);
        if (!Set.of("PARTIAL", "FAILED").contains(job.get("status"))) throw new ResponseStatusException(HttpStatus.CONFLICT, "Only partially or fully failed jobs can retry failed rows");
        int count = jdbc.update("UPDATE bulk_job_records SET status='PENDING',error_message=NULL,updated_at=now() WHERE job_id=? AND status='FAILED' AND error_message IS DISTINCT FROM 'Duplicate mapped row'", jobId);
        if (count == 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "There are no failed rows to retry");
        jdbc.update("UPDATE bulk_jobs SET failed_rows=failed_rows-?,completed_rows=completed_rows-?,status='READY',updated_at=now() WHERE id=?", count, count, jobId);
        return Map.of("jobId", jobId, "status", "READY", "rowsToRetry", count);
    }

    public Map<String, Object> cancel(UUID workspaceId, UUID userId, UUID jobId) {
        access(workspaceId, userId, "bulk:run");
        int count = jdbc.update("UPDATE bulk_jobs SET status='CANCEL_REQUESTED',updated_at=now() WHERE id=? AND workspace_id=? AND status='RUNNING'", jobId, workspaceId);
        if (count == 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Only a running bulk job can be cancelled");
        return Map.of("jobId", jobId, "status", "CANCEL_REQUESTED");
    }

    @Transactional(readOnly = true)
    public byte[] sample(UUID workspaceId, UUID userId, UUID templateId) {
        access(workspaceId, userId, "bulk:run");
        List<String> schemas = jdbc.query("""
                SELECT d.field_schema::text FROM workspaces w
                JOIN templates t ON t.organization_id=w.organization_id AND t.id=? AND t.status='PUBLISHED'
                JOIN document_types d ON d.id=t.document_type_id AND d.organization_id=w.organization_id AND d.status='ACTIVE'
                WHERE w.id=? AND (t.scope='ORG' OR t.workspace_id=? AND (t.scope='WORKSPACE' OR t.owner_id=?))
                """, (rs, n) -> rs.getString(1), templateId, workspaceId, workspaceId, userId);
        if (schemas.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Published template was not found");
        try {
            JsonNode schema = mapper.readTree(schemas.get(0));
            List<String> keys = new ArrayList<>();
            collectFieldKeys(schema, keys);
            if (keys.isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Template document type has no sampleable fields");
            return (String.join(",", keys.stream().map(this::csvCell).toList()) + "\r\n").getBytes(StandardCharsets.UTF_8);
        } catch (ResponseStatusException ex) { throw ex; }
        catch (Exception ex) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not create sample CSV"); }
    }

    @Transactional(readOnly = true)
    public byte[] download(UUID workspaceId, UUID userId, UUID jobId) {
        access(workspaceId, userId, "bulk:run");
        job(workspaceId, jobId);
        List<Map<String, Object>> docs = jdbc.queryForList("""
                SELECT r.row_number,r.generated_document_id,
                       (SELECT v.content::text FROM document_versions v WHERE v.document_id=r.generated_document_id ORDER BY v.version_no DESC LIMIT 1) AS content
                FROM bulk_job_records r WHERE r.job_id=? AND r.status='SUCCEEDED' ORDER BY r.row_number
                """, jobId);
        if (docs.isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT, "No generated rows are available to download");
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream(); ZipOutputStream zip = new ZipOutputStream(bytes, StandardCharsets.UTF_8)) {
            for (Map<String, Object> doc : docs) {
                String content = String.valueOf(doc.get("content"));
                zip.putNextEntry(new ZipEntry("row-" + doc.get("row_number") + "-" + doc.get("generated_document_id") + ".json"));
                zip.write(content.getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
            zip.finish();
            return bytes.toByteArray();
        } catch (Exception ex) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not package bulk results"); }
    }

    private void collectFieldKeys(JsonNode node, List<String> keys) {
        if (node == null) return;
        if (node.isObject()) {
            JsonNode key = node.get("key");
            if (key != null && key.isTextual()) keys.add(key.asText());
            node.fields().forEachRemaining(entry -> collectFieldKeys(entry.getValue(), keys));
        } else if (node.isArray()) node.forEach(child -> collectFieldKeys(child, keys));
    }
    private String csvCell(String value) { return "\"" + value.replace("\"", "\"\"") + "\""; }

    private List<List<String>> parseXlsx(byte[] bytes) {
        try {
            Map<String, byte[]> files = new HashMap<>();
            try (ZipInputStream zip = new ZipInputStream(new java.io.ByteArrayInputStream(bytes), StandardCharsets.UTF_8)) {
                ZipEntry entry; byte[] buffer = new byte[8192];
                while ((entry = zip.getNextEntry()) != null) {
                    if (!entry.isDirectory() && (entry.getName().equals("xl/sharedStrings.xml") || entry.getName().equals("xl/worksheets/sheet1.xml"))) {
                        ByteArrayOutputStream out = new ByteArrayOutputStream(); int n;
                        while ((n = zip.read(buffer)) >= 0) { if (out.size() + n > 10 * 1024 * 1024) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "XLSX worksheet is too large"); out.write(buffer, 0, n); }
                        files.put(entry.getName(), out.toByteArray());
                    }
                }
            }
            byte[] sheet = files.get("xl/worksheets/sheet1.xml");
            if (sheet == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "XLSX must contain a first worksheet");
            List<String> shared = new ArrayList<>();
            if (files.containsKey("xl/sharedStrings.xml")) {
                var doc = xml(files.get("xl/sharedStrings.xml")); NodeList strings = doc.getElementsByTagNameNS("*", "si");
                for (int i = 0; i < strings.getLength(); i++) shared.add(strings.item(i).getTextContent());
            }
            var doc = xml(sheet); NodeList rowNodes = doc.getElementsByTagNameNS("*", "row"); List<List<String>> table = new ArrayList<>();
            for (int i = 0; i < rowNodes.getLength(); i++) {
                NodeList cells = ((Element) rowNodes.item(i)).getElementsByTagNameNS("*", "c"); Map<Integer, String> values = new TreeMap<>(); int max = -1;
                for (int c = 0; c < cells.getLength(); c++) {
                    Element cell = (Element) cells.item(c); int col = columnIndex(cell.getAttribute("r"));
                    NodeList valueNodes = cell.getElementsByTagNameNS("*", "v"); String value = valueNodes.getLength() == 0 ? cell.getTextContent() : valueNodes.item(0).getTextContent();
                    if ("s".equals(cell.getAttribute("t"))) value = shared.get(Integer.parseInt(value));
                    else if ("inlineStr".equals(cell.getAttribute("t"))) value = cell.getTextContent();
                    values.put(col, value); max = Math.max(max, col);
                }
                List<String> row = new ArrayList<>(); for (int c = 0; c <= max; c++) row.add(values.getOrDefault(c, ""));
                if (row.stream().anyMatch(v -> !v.isBlank())) table.add(row);
                if (table.size() > MAX_ROWS + 1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "XLSX exceeds 1,000 data rows");
            }
            return table;
        } catch (ResponseStatusException ex) { throw ex; }
        catch (Exception ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "XLSX workbook is invalid or unsupported"); }
    }

    private org.w3c.dom.Document xml(byte[] bytes) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance(); factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setXIncludeAware(false); factory.setExpandEntityReferences(false);
        return factory.newDocumentBuilder().parse(new java.io.ByteArrayInputStream(bytes));
    }
    private int columnIndex(String ref) {
        int n = 0; for (int i = 0; i < ref.length() && Character.isLetter(ref.charAt(i)); i++) n = n * 26 + Character.toUpperCase(ref.charAt(i)) - 'A' + 1;
        return n - 1;
    }

    private void process(UUID workspaceId, UUID userId, UUID jobId) {
        try {
            Map<String, Object> job = job(workspaceId, jobId);
            UUID typeId = (UUID) job.get("document_type_id"), templateId = (UUID) job.get("template_id");
            List<Map<String, Object>> rows = jdbc.queryForList("SELECT id,row_number,mapped_values,attempt_count FROM bulk_job_records WHERE job_id=? AND status='PENDING' ORDER BY row_number", jobId);
            for (Map<String, Object> row : rows) {
                if ("CANCEL_REQUESTED".equals(jdbc.queryForObject("SELECT status FROM bulk_jobs WHERE id=?", String.class, jobId))) break;
                String state = "FAILED", error = null; UUID docId = null;
                try {
                    JsonNode values = mapper.readTree(String.valueOf(row.get("mapped_values")));
                    var outcome = generation.generate(workspaceId, userId, "bulk-" + jobId + "-" + row.get("row_number") + "-" + ((Number) row.get("attempt_count")).intValue(),
                            new GenerateDocumentRequest(typeId, templateId, null, "en", List.of(), values));
                    if (outcome.status() < 300) { state = "SUCCEEDED"; String rawId = outcome.data().path("documentId").asText(null); if (rawId != null) docId = UUID.fromString(rawId); }
                    else error = outcome.data().path("message").asText("Row generation failed");
                } catch (Exception ex) { error = ex.getMessage() == null ? "Row generation failed" : ex.getMessage().substring(0, Math.min(900, ex.getMessage().length())); }
                jdbc.update("UPDATE bulk_job_records SET status=?,attempt_count=attempt_count+1,error_message=?,generated_document_id=?,updated_at=now() WHERE id=?", state, error, docId, row.get("id"));
                jdbc.update("UPDATE bulk_jobs SET completed_rows=completed_rows+1,failed_rows=failed_rows+?,updated_at=now() WHERE id=?", "SUCCEEDED".equals(state) ? 0 : 1, jobId);
            }
            jdbc.update("UPDATE bulk_jobs SET status=CASE WHEN status='CANCEL_REQUESTED' THEN 'CANCELLED' WHEN failed_rows=0 THEN 'SUCCEEDED' WHEN completed_rows=total_rows THEN 'PARTIAL' ELSE 'FAILED' END,updated_at=now() WHERE id=?", jobId);
        } catch (Exception ex) {
            jdbc.update("UPDATE bulk_jobs SET status='FAILED',updated_at=now() WHERE id=?", jobId);
        }
    }

    private void access(UUID ws, UUID user, String permission) { permissions.require(ws, user, permission); entitlements.require(ws, "bulk.generate"); }
    private Map<String, Object> job(UUID ws, UUID id) {
        List<Map<String, Object>> result = jdbc.queryForList("SELECT * FROM bulk_jobs WHERE id=? AND workspace_id=?", id, ws);
        if (result.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bulk job was not found");
        return new LinkedHashMap<>(result.get(0));
    }
    private String json(Object value) { try { return mapper.writeValueAsString(value); } catch (Exception e) { throw new IllegalStateException(e); } }
    private List<List<String>> parse(String text) {
        List<List<String>> rows = new ArrayList<>(); List<String> row = new ArrayList<>(); StringBuilder cell = new StringBuilder(); boolean quoted = false;
        for (int i = 0; i < text.length(); i++) { char ch = text.charAt(i);
            if (quoted) { if (ch == '"' && i + 1 < text.length() && text.charAt(i + 1) == '"') { cell.append('"'); i++; } else if (ch == '"') quoted = false; else cell.append(ch); }
            else if (ch == '"' && cell.length() == 0) quoted = true;
            else if (ch == ',') { row.add(cell.toString().trim()); cell.setLength(0); }
            else if (ch == '\n' || ch == '\r') { if (ch == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') i++; row.add(cell.toString().trim()); cell.setLength(0); if (row.stream().anyMatch(s -> !s.isEmpty())) rows.add(row); row = new ArrayList<>(); }
            else cell.append(ch);
        }
        if (quoted) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CSV contains an unterminated quoted field");
        row.add(cell.toString().trim()); if (row.stream().anyMatch(s -> !s.isEmpty())) rows.add(row); return rows;
    }
}
