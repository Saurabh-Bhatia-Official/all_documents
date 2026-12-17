package com.complexinnovators.udgms.localization.service;

import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
import com.complexinnovators.udgms.template.service.TemplateLayoutValidator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class LocalizationService {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;
    private final WorkspacePermissionService permissions;
    private final FeatureEntitlementService entitlements;
    private final TemplateLayoutValidator validator;

    public LocalizationService(JdbcTemplate jdbc, ObjectMapper mapper, WorkspacePermissionService permissions,
                               FeatureEntitlementService entitlements, TemplateLayoutValidator validator) {
        this.jdbc = jdbc; this.mapper = mapper; this.permissions = permissions;
        this.entitlements = entitlements; this.validator = validator;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> languages() {
        return jdbc.queryForList("SELECT code,name,native_name AS \"nativeName\",is_default AS \"default\" FROM languages WHERE enabled ORDER BY is_default DESC,code");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getTemplateTranslation(UUID workspaceId, UUID userId, UUID templateId, String language) {
        permissions.require(workspaceId, userId, "template:read"); entitlements.require(workspaceId, "localization.manage");
        TemplateRef ref = template(workspaceId, userId, templateId, false);
        String lang = normalizeLanguage(language);
        List<String> values = jdbc.query("SELECT translated_layout::text FROM template_translations WHERE template_id=? AND version_no=? AND language_code=?",
                (rs, row) -> rs.getString(1), templateId, ref.versionNo(), lang);
        if (values.isEmpty()) {
            Map<String, Object> response = new LinkedHashMap<>(); response.put("templateId", templateId); response.put("version", ref.versionNo());
            response.put("language", lang); response.put("translated", false); response.put("fallbackLanguage", "en");
            response.put("layout", parse(ref.baseLayout()));
            response.put("warnings", "en".equals(lang) ? List.of() : List.of("No " + lang + " translation exists; using the default English layout."));
            return response;
        }
        return Map.of("templateId", templateId, "version", ref.versionNo(), "language", lang, "translated", true,
                "layout", parse(values.get(0)), "warnings", List.of());
    }

    @Transactional
    public Map<String, Object> putTemplateTranslation(UUID workspaceId, UUID userId, UUID templateId, String language, JsonNode layout) {
        permissions.require(workspaceId, userId, "template:update"); permissions.require(workspaceId, userId, "template:read"); entitlements.require(workspaceId, "localization.manage");
        TemplateRef ref = template(workspaceId, userId, templateId, true);
        String lang = normalizeLanguage(language);
        if ("en".equals(lang)) bad("English is the source language and does not need a translation record");
        if (layout == null || !layout.isObject()) bad("Translated layout must be a JSON object");
        try { validator.validate(layout, parse(ref.fieldSchema())); }
        catch (ResponseStatusException ex) { throw ex; }
        jdbc.update("""
                INSERT INTO template_translations(template_id,version_no,language_code,translated_layout,updated_by)
                VALUES (?,?,?,?::jsonb,?)
                ON CONFLICT (template_id,version_no,language_code) DO UPDATE
                SET translated_layout=EXCLUDED.translated_layout,updated_by=EXCLUDED.updated_by,updated_at=now()
                """, templateId, ref.versionNo(), lang, json(layout), userId);
        return getTemplateTranslation(workspaceId, userId, templateId, lang);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getFieldLabels(UUID workspaceId, UUID userId, UUID typeId, String language) {
        permissions.require(workspaceId, userId, "doctype:read"); entitlements.require(workspaceId, "localization.manage");
        String lang = normalizeLanguage(language); JsonNode schema = fieldSchema(workspaceId, typeId);
        Map<String, String> defaults = new LinkedHashMap<>(); collectDefaults(schema, defaults);
        Map<String, String> translated = new LinkedHashMap<>();
        jdbc.query("SELECT field_key,label FROM field_label_translations WHERE document_type_id=? AND language_code=?",
                (org.springframework.jdbc.core.RowCallbackHandler) rs -> translated.put(rs.getString(1), rs.getString(2)), typeId, lang);
        Map<String, String> result = new LinkedHashMap<>(); List<String> warnings = new ArrayList<>();
        defaults.forEach((key, value) -> { String label = translated.get(key); if (label == null) { result.put(key, value); if (!"en".equals(lang)) warnings.add("Missing " + lang + " label for field " + key + "; using the default label."); } else result.put(key, label); });
        return Map.of("documentTypeId", typeId, "language", lang, "labels", result, "warnings", warnings);
    }

    @Transactional
    public Map<String, Object> putFieldLabels(UUID workspaceId, UUID userId, UUID typeId, String language, Map<String, String> labels) {
        permissions.require(workspaceId, userId, "form:manage"); permissions.require(workspaceId, userId, "doctype:read"); entitlements.require(workspaceId, "localization.manage");
        String lang = normalizeLanguage(language);
        if ("en".equals(lang)) bad("English is the source language and does not need translated labels");
        JsonNode schema = fieldSchema(workspaceId, typeId); Map<String, String> defaults = new LinkedHashMap<>(); collectDefaults(schema, defaults);
        if (labels == null || labels.isEmpty() || !defaults.keySet().containsAll(labels.keySet())) bad("Labels must use field keys from this document type");
        labels.forEach((key, value) -> { if (value == null || value.isBlank() || value.length() > 300) bad("Field labels must be 1 to 300 characters"); });
        jdbc.update("DELETE FROM field_label_translations WHERE document_type_id=? AND language_code=?", typeId, lang);
        labels.forEach((key, value) -> jdbc.update("INSERT INTO field_label_translations(document_type_id,language_code,field_key,label,updated_by) VALUES (?,?,?,?,?)", typeId, lang, key, value.trim(), userId));
        return getFieldLabels(workspaceId, userId, typeId, lang);
    }

    @Transactional(readOnly = true)
    public LocalizedLayout localizedLayout(UUID templateId, int versionNo, String language, JsonNode baseLayout) {
        String lang = normalizeLanguage(language);
        if ("en".equals(lang)) return new LocalizedLayout(baseLayout, lang, List.of());
        List<String> layouts = jdbc.query("SELECT translated_layout::text FROM template_translations WHERE template_id=? AND version_no=? AND language_code=?",
                (rs, row) -> rs.getString(1), templateId, versionNo, lang);
        if (layouts.isEmpty()) return new LocalizedLayout(baseLayout, lang,
                List.of("No " + lang + " template translation exists; the default English layout was used."));
        return new LocalizedLayout(parse(layouts.get(0)), lang, List.of());
    }

    public String normalizeLanguage(String requested) {
        String value = requested == null || requested.isBlank() ? "en" : requested;
        if (!value.matches("[a-z]{2,3}(?:-[A-Z]{2})?")) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "language must be a valid short BCP-47 tag");
        String code = value.split("-", 2)[0];
        Boolean enabled = jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM languages WHERE code=? AND enabled)", Boolean.class, code);
        if (!Boolean.TRUE.equals(enabled)) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Unsupported language. Enabled languages are en, hi, and mr.");
        return code;
    }

    public String forWorkspace(UUID workspaceId, String requested) {
        String code = normalizeLanguage(requested);
        if (!"en".equals(code)) entitlements.require(workspaceId, "localization.manage");
        return code;
    }

    private TemplateRef template(UUID ws, UUID user, UUID id, boolean write) {
        UUID org = organization(ws);
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT t.current_version_no,t.status,t.scope,t.workspace_id,t.owner_id,
                       v.layout::text AS base_layout,d.field_schema::text AS field_schema
                FROM templates t JOIN document_types d ON d.id=t.document_type_id AND d.organization_id=t.organization_id
                LEFT JOIN template_versions v ON v.template_id=t.id AND v.version_no=t.current_version_no
                WHERE t.id=? AND t.organization_id=?
                """, id, org);
        if (rows.isEmpty()) throw missing();
        Map<String, Object> row = rows.get(0);
        String scope = String.valueOf(row.get("scope"));
        boolean visible = "ORG".equals(scope) || "WORKSPACE".equals(scope) && ws.equals(row.get("workspace_id"))
                || "PERSONAL".equals(scope) && ws.equals(row.get("workspace_id")) && user.equals(row.get("owner_id"));
        if (!visible || !"PUBLISHED".equals(row.get("status")) || row.get("current_version_no") == null || row.get("base_layout") == null) throw missing();
        return new TemplateRef(((Number) row.get("current_version_no")).intValue(), String.valueOf(row.get("base_layout")), String.valueOf(row.get("field_schema")));
    }
    private JsonNode fieldSchema(UUID ws, UUID typeId) {
        UUID org = organization(ws);
        List<String> schemas = jdbc.query("SELECT field_schema::text FROM document_types WHERE id=? AND organization_id=? AND status='ACTIVE'", (rs, n) -> rs.getString(1), typeId, org);
        if (schemas.isEmpty()) throw missing();
        return parse(schemas.get(0));
    }
    private void collectDefaults(JsonNode node, Map<String, String> labels) {
        if (node == null) return;
        if (node.isObject()) {
            JsonNode key = node.get("key");
            if (key != null && key.isTextual()) { String k = key.asText(); JsonNode label = node.hasNonNull("label") ? node.get("label") : node.get("name"); labels.put(k, label != null && label.isTextual() ? label.asText() : k); }
            node.fields().forEachRemaining(e -> collectDefaults(e.getValue(), labels));
        } else if (node.isArray()) node.forEach(child -> collectDefaults(child, labels));
    }
    private UUID organization(UUID ws) {
        List<UUID> values = jdbc.query("SELECT organization_id FROM workspaces WHERE id=?", (rs, n) -> rs.getObject(1, UUID.class), ws);
        if (values.isEmpty()) throw missing(); return values.get(0);
    }
    private JsonNode parse(String value) { try { return mapper.readTree(value); } catch (Exception ex) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Stored localization JSON is invalid"); } }
    private String json(JsonNode value) { try { return mapper.writeValueAsString(value); } catch (Exception ex) { throw new IllegalArgumentException("Invalid JSON"); } }
    private void bad(String message) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
    private ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "Localization resource was not found"); }
    public record LocalizedLayout(JsonNode layout, String language, List<String> warnings) { }
    private record TemplateRef(int versionNo, String baseLayout, String fieldSchema) { }
}
