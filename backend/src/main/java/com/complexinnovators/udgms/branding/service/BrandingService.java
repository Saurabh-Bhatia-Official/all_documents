package com.complexinnovators.udgms.branding.service;

import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.MessageDigest;
import java.util.*;

@Service
public class BrandingService {
    private static final Set<String> PROFILE_KEYS = Set.of("name", "companyInfo", "colors", "headerText", "footerText", "watermarkText");
    private static final Set<String> COMPANY_KEYS = Set.of("companyName", "legalName", "address", "phone", "email", "website");
    private static final Set<String> COLOR_KEYS = Set.of("primary", "secondary", "accent", "text", "background");
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;
    private final WorkspacePermissionService permissions;
    private final FeatureEntitlementService entitlements;

    public BrandingService(JdbcTemplate jdbc, ObjectMapper mapper, WorkspacePermissionService permissions,
                           FeatureEntitlementService entitlements) {
        this.jdbc = jdbc; this.mapper = mapper; this.permissions = permissions; this.entitlements = entitlements;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(UUID workspaceId, UUID userId) {
        UUID org = access(workspaceId, userId);
        List<Map<String, Object>> profiles = jdbc.queryForList(profileSelect() + " WHERE organization_id=? ORDER BY is_default DESC,name", org);
        profiles.forEach(this::decodeProfile);
        return profiles;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(UUID workspaceId, UUID userId, UUID profileId) {
        UUID org = access(workspaceId, userId);
        Map<String, Object> profile = profile(org, profileId);
        decodeProfile(profile);
        profile.put("assets", jdbc.queryForList("SELECT id,kind,file_name AS \"fileName\",content_type AS \"contentType\",size_bytes AS \"sizeBytes\",sha256,licensed,created_at AS \"createdAt\" FROM branding_assets WHERE profile_id=? ORDER BY created_at DESC", profileId));
        return profile;
    }

    @Transactional
    public Map<String, Object> create(UUID workspaceId, UUID userId, Map<String, Object> request) {
        UUID org = access(workspaceId, userId);
        validateRequest(request, true);
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO branding_profiles(id,organization_id,name,company_info,colors,header_text,footer_text,watermark_text,created_by) VALUES (?,?,?,?::jsonb,?::jsonb,?,?,?,?)",
                id, org, request.get("name"), json(request.getOrDefault("companyInfo", Map.of())), json(request.getOrDefault("colors", Map.of())),
                request.getOrDefault("headerText", ""), request.getOrDefault("footerText", ""), request.getOrDefault("watermarkText", ""), userId);
        return get(workspaceId, userId, id);
    }

    @Transactional
    public Map<String, Object> patch(UUID workspaceId, UUID userId, UUID profileId, Map<String, Object> request) {
        UUID org = access(workspaceId, userId);
        if (request == null || request.isEmpty() || !PROFILE_KEYS.containsAll(request.keySet())) bad("Only name, companyInfo, colors, headerText, footerText, and watermarkText can be changed");
        Map<String, Object> current = profile(org, profileId);
        decodeProfile(current);
        current.putAll(request);
        if (request.containsKey("headerText") && request.get("headerText") == null) current.put("headerText", "");
        if (request.containsKey("footerText") && request.get("footerText") == null) current.put("footerText", "");
        if (request.containsKey("watermarkText") && request.get("watermarkText") == null) current.put("watermarkText", "");
        if (request.containsKey("companyInfo") && request.get("companyInfo") == null) current.put("companyInfo", Map.of());
        if (request.containsKey("colors") && request.get("colors") == null) current.put("colors", Map.of());
        validateRequest(current, false);
        jdbc.update("UPDATE branding_profiles SET name=?,company_info=?::jsonb,colors=?::jsonb,header_text=?,footer_text=?,watermark_text=?,updated_at=now() WHERE id=? AND organization_id=?",
                current.get("name"), json(current.get("companyInfo")), json(current.get("colors")), current.get("headerText"), current.get("footerText"), current.get("watermarkText"), profileId, org);
        return get(workspaceId, userId, profileId);
    }

    @Transactional
    public Map<String, Object> setDefault(UUID workspaceId, UUID userId, UUID profileId) {
        UUID org = access(workspaceId, userId);
        profile(org, profileId);
        jdbc.update("UPDATE branding_profiles SET is_default=FALSE,updated_at=now() WHERE organization_id=? AND is_default", org);
        jdbc.update("UPDATE branding_profiles SET is_default=TRUE,updated_at=now() WHERE id=? AND organization_id=?", profileId, org);
        return get(workspaceId, userId, profileId);
    }

    @Transactional
    public Map<String, Object> uploadAsset(UUID workspaceId, UUID userId, UUID profileId, String kind, MultipartFile file, boolean licensed) {
        UUID org = access(workspaceId, userId);
        profile(org, profileId);
        String type = kind == null ? "" : kind.toUpperCase(Locale.ROOT);
        if (!Set.of("LOGO", "LETTERHEAD", "WATERMARK", "FONT").contains(type)) bad("kind must be LOGO, LETTERHEAD, WATERMARK, or FONT");
        if (file == null || file.isEmpty()) bad("An asset file is required");
        long limit = "FONT".equals(type) ? 5L * 1024 * 1024 : 2L * 1024 * 1024;
        if (file.getSize() > limit) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Asset exceeds the allowed size");
        byte[] bytes;
        try { bytes = file.getBytes(); } catch (IOException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Asset could not be read"); }
        String contentType = detectType(type, file.getOriginalFilename(), bytes);
        if ("FONT".equals(type) && !licensed) bad("Confirm that the font is licensed for embedding before upload");
        String filename = safeFilename(file.getOriginalFilename());
        UUID assetId = UUID.randomUUID();
        jdbc.update("INSERT INTO branding_assets(id,profile_id,kind,file_name,content_type,content,size_bytes,sha256,licensed) VALUES (?,?,?,?,?,?,?, ?,?)",
                assetId, profileId, type, filename, contentType, bytes, bytes.length, sha256(bytes), "FONT".equals(type) && licensed);
        return jdbc.queryForMap("SELECT id,kind,file_name AS \"fileName\",content_type AS \"contentType\",size_bytes AS \"sizeBytes\",sha256,licensed,created_at AS \"createdAt\" FROM branding_assets WHERE id=?", assetId);
    }

    @Transactional(readOnly = true)
    public Asset downloadAsset(UUID workspaceId, UUID userId, UUID assetId) {
        UUID org = access(workspaceId, userId);
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT a.id,a.kind,a.file_name,a.content_type,a.content,a.size_bytes FROM branding_assets a JOIN branding_profiles p ON p.id=a.profile_id WHERE a.id=? AND p.organization_id=?", assetId, org);
        if (rows.isEmpty()) throw missing();
        Map<String, Object> row = rows.get(0);
        return new Asset((byte[]) row.get("content"), String.valueOf(row.get("content_type")), String.valueOf(row.get("file_name")), String.valueOf(row.get("kind")));
    }

    private UUID access(UUID workspaceId, UUID userId) {
        permissions.require(workspaceId, userId, "branding:manage");
        entitlements.require(workspaceId, "branding.manage");
        List<UUID> orgs = jdbc.query("SELECT organization_id FROM workspaces WHERE id=?", (rs, n) -> rs.getObject(1, UUID.class), workspaceId);
        if (orgs.isEmpty()) throw missing();
        return orgs.get(0);
    }
    private String profileSelect() { return "SELECT id,name,company_info::text AS \"companyInfo\",colors::text AS colors,header_text AS \"headerText\",footer_text AS \"footerText\",watermark_text AS \"watermarkText\",is_default AS \"isDefault\",created_at AS \"createdAt\",updated_at AS \"updatedAt\" FROM branding_profiles"; }
    private Map<String, Object> profile(UUID org, UUID id) {
        List<Map<String, Object>> rows = jdbc.queryForList(profileSelect() + " WHERE organization_id=? AND id=?", org, id);
        if (rows.isEmpty()) throw missing();
        return new LinkedHashMap<>(rows.get(0));
    }
    private void decodeProfile(Map<String, Object> p) {
        p.put("companyInfo", readJson(String.valueOf(p.get("companyInfo"))));
        p.put("colors", readJson(String.valueOf(p.get("colors"))));
    }
    private Object readJson(String value) { try { return mapper.readValue(value, Object.class); } catch (Exception ex) { return Map.of(); } }
    private void validateRequest(Map<String, Object> request, boolean create) {
        if (request == null || !PROFILE_KEYS.containsAll(request.keySet())) bad("Unsupported branding profile field");
        if (create && !(request.get("name") instanceof String)) bad("Profile name is required");
        Object name = request.get("name"); if (!(name instanceof String s) || s.isBlank() || s.length() > 120) bad("Profile name must be 1 to 120 characters");
        validateText(request.get("headerText"), 2000, "headerText"); validateText(request.get("footerText"), 2000, "footerText"); validateText(request.get("watermarkText"), 500, "watermarkText");
        validateObject(request.get("companyInfo"), COMPANY_KEYS, false);
        validateObject(request.get("colors"), COLOR_KEYS, true);
    }
    private void validateObject(Object value, Set<String> allowed, boolean color) {
        if (value == null) return;
        if (!(value instanceof Map<?, ?> map) || !allowed.containsAll(map.keySet())) bad("Invalid branding object keys");
        for (var entry : ((Map<?, ?>) value).entrySet()) {
            if (!(entry.getKey() instanceof String key) || !(entry.getValue() instanceof String s) || s.length() > (color ? 7 : 1000)) bad("Invalid branding value");
            String s = (String) entry.getValue();
            if (color && !s.matches("#[0-9A-Fa-f]{6}")) bad("Colors must use six-digit hex values");
        }
    }
    private void validateText(Object value, int max, String field) {
        if (value != null && (!(value instanceof String s) || s.length() > max)) bad(field + " exceeds the allowed length");
    }
    private String detectType(String kind, String originalName, byte[] bytes) {
        String name = originalName == null ? "" : originalName.toLowerCase(Locale.ROOT);
        if ("FONT".equals(kind)) {
            boolean ttf = bytes.length >= 4 && bytes[0] == 0 && bytes[1] == 1 && bytes[2] == 0 && bytes[3] == 0;
            boolean otf = bytes.length >= 4 && bytes[0] == 'O' && bytes[1] == 'T' && bytes[2] == 'T' && bytes[3] == 'O';
            if (!(ttf || otf) || !(name.endsWith(".ttf") || name.endsWith(".otf"))) bad("Only valid TTF or OTF font files are accepted");
            return "font/" + (ttf ? "ttf" : "otf");
        }
        boolean png = bytes.length >= 8 && (bytes[0] & 0xff) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G';
        boolean jpeg = bytes.length >= 3 && (bytes[0] & 0xff) == 0xff && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff;
        boolean webp = bytes.length >= 12 && new String(bytes, 0, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("RIFF") && new String(bytes, 8, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("WEBP");
        if (png && name.endsWith(".png")) return "image/png";
        if (jpeg && (name.endsWith(".jpg") || name.endsWith(".jpeg"))) return "image/jpeg";
        if (webp && name.endsWith(".webp")) return "image/webp";
        bad("Image assets must be valid PNG, JPEG, or WebP files matching their extension");
        return "application/octet-stream";
    }
    private String safeFilename(String name) {
        String base = name == null ? "asset" : name.replace('\\', '/'); base = base.substring(base.lastIndexOf('/') + 1);
        base = base.replaceAll("[^A-Za-z0-9._-]", "_"); return base.substring(0, Math.min(base.length(), 255));
    }
    private String json(Object value) { try { return mapper.writeValueAsString(value); } catch (Exception ex) { throw new IllegalArgumentException("Invalid JSON"); } }
    private String sha256(byte[] bytes) { try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); } catch (Exception ex) { throw new IllegalStateException(ex); } }
    private void bad(String message) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
    private ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "Branding resource was not found"); }
    public record Asset(byte[] bytes, String contentType, String filename, String kind) { }
}
