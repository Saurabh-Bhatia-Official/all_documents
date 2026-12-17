package com.complexinnovators.udgms.editor.service;

import com.complexinnovators.udgms.documenttype.repository.DocumentTypeRepository;
import com.complexinnovators.udgms.editor.dto.RegenerateDocumentRequest;
import com.complexinnovators.udgms.editor.dto.UpdateDocumentContentRequest;
import com.complexinnovators.udgms.generator.entity.GeneratedDocument;
import com.complexinnovators.udgms.generator.entity.GeneratedDocumentVersion;
import com.complexinnovators.udgms.generator.repository.GeneratedDocumentRepository;
import com.complexinnovators.udgms.generator.repository.GeneratedDocumentVersionRepository;
import com.complexinnovators.udgms.generator.service.GenerationRenderer;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
import com.complexinnovators.udgms.template.repository.TemplateVersionRepository;
import com.complexinnovators.udgms.template.service.TemplateLayoutValidator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class DocumentEditorService {
    private static final int MAX_LAYOUT_BYTES = 1_000_000;

    private final GeneratedDocumentRepository documents;
    private final GeneratedDocumentVersionRepository versions;
    private final DocumentTypeRepository types;
    private final TemplateVersionRepository templateVersions;
    private final WorkspacePermissionService permissions;
    private final FeatureEntitlementService entitlements;
    private final GenerationRenderer renderer;
    private final ObjectMapper mapper;
    private final TemplateLayoutValidator layoutValidator;

    public DocumentEditorService(GeneratedDocumentRepository documents,
                                 GeneratedDocumentVersionRepository versions,
                                 DocumentTypeRepository types,
                                 TemplateVersionRepository templateVersions,
                                 WorkspacePermissionService permissions,
                                 FeatureEntitlementService entitlements,
                                 GenerationRenderer renderer,
                                 ObjectMapper mapper,
                                 TemplateLayoutValidator layoutValidator) {
        this.documents = documents;
        this.versions = versions;
        this.types = types;
        this.templateVersions = templateVersions;
        this.permissions = permissions;
        this.entitlements = entitlements;
        this.renderer = renderer;
        this.mapper = mapper;
        this.layoutValidator = layoutValidator;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getContent(UUID workspaceId, UUID documentId, UUID userId) {
        permissions.require(workspaceId, userId, "document:read");
        entitlements.require(workspaceId, "document.preview");
        GeneratedDocument document = requireDocument(workspaceId, documentId);
        return response(document, latestVersion(documentId));
    }

    @Transactional
    public Map<String, Object> updateContent(UUID workspaceId, UUID documentId, UUID userId,
                                             UpdateDocumentContentRequest request) {
        permissions.require(workspaceId, userId, "document:update");
        entitlements.require(workspaceId, "document.edit");
        GeneratedDocument document = requireDocument(workspaceId, documentId);
        requireEditable(document);
        requireExpectedVersion(document, request.expectedVersion());
        validateLayout(document, request.layout());

        GeneratedDocumentVersion current = latestVersion(documentId);
        ObjectNode content = objectContent(current);
        content.set("layout", request.layout().deepCopy());
        saveVersion(document, current, content, current.getFieldValues(), userId);
        return response(document, latestVersion(documentId));
    }

    @Transactional
    public Map<String, Object> regenerate(UUID workspaceId, UUID documentId, UUID userId,
                                          RegenerateDocumentRequest request) {
        permissions.require(workspaceId, userId, "document:update");
        entitlements.require(workspaceId, "document.edit");
        GeneratedDocument document = requireDocument(workspaceId, documentId);
        requireEditable(document);
        requireExpectedVersion(document, request.expectedVersion());
        GeneratedDocumentVersion current = latestVersion(documentId);
        var templateVersion = templateVersions
                .findByTemplateIdAndVersionNo(document.getTemplateId(), document.getTemplateVersionNo())
                .orElseThrow(DocumentEditorService::notFound);
        validateLayout(document, templateVersion.getLayout());

        JsonNode rendered = renderer.render(templateVersion.getLayout(), current.getFieldValues());
        ObjectNode content = mapper.createObjectNode();
        content.put("templateId", document.getTemplateId().toString());
        content.put("templateVersion", document.getTemplateVersionNo());
        content.put("language", document.getLanguage());
        content.set("layout", rendered);
        saveVersion(document, current, content, current.getFieldValues(), userId);
        return response(document, latestVersion(documentId));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> preview(UUID workspaceId, UUID documentId, UUID userId, JsonNode candidateLayout) {
        permissions.require(workspaceId, userId, "document:read");
        entitlements.require(workspaceId, "document.preview");
        GeneratedDocument document = requireDocument(workspaceId, documentId);
        GeneratedDocumentVersion current = latestVersion(documentId);
        JsonNode layout = candidateLayout == null ? current.getContent().path("layout") : candidateLayout;
        validateLayout(document, layout);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("documentId", documentId);
        result.put("version", document.getVersion());
        result.put("preview", renderer.render(layout, current.getFieldValues()));
        return result;
    }

    private void saveVersion(GeneratedDocument document, GeneratedDocumentVersion current,
                             JsonNode content, JsonNode values, UUID userId) {
        versions.save(new GeneratedDocumentVersion(document.getOrganizationId(), document.getId(),
                current.getVersionNo() + 1, content, values, hash(content), userId));
        document.markEdited();
        try {
            documents.saveAndFlush(document);
        } catch (ObjectOptimisticLockingFailureException | DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Document changed while it was being edited; reload the latest version and retry");
        }
    }

    private void validateLayout(GeneratedDocument document, JsonNode layout) {
        if (layout == null || !layout.isObject() || !layout.path("body").isArray() || layout.path("body").isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Document layout requires a non-empty body array");
        }
        try {
            if (mapper.writeValueAsBytes(layout).length > MAX_LAYOUT_BYTES) {
                throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Document layout exceeds 1 MB");
            }
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Document layout could not be read");
        }
        var type = types.findByIdAndOrganizationId(document.getDocumentTypeId(), document.getOrganizationId())
                .orElseThrow(DocumentEditorService::notFound);
        // Keep editor changes inside the same component and field contract used at publication.
        layoutValidator.validate(layout, type.getFieldSchema());
    }

    private Map<String, Object> response(GeneratedDocument document, GeneratedDocumentVersion version) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("documentId", document.getId());
        result.put("state", document.getState());
        result.put("version", document.getVersion());
        result.put("documentVersion", version.getVersionNo());
        result.put("content", version.getContent());
        result.put("contentHash", version.getContentHash());
        result.put("updatedAt", document.getUpdatedAt());
        return result;
    }

    private ObjectNode objectContent(GeneratedDocumentVersion version) {
        JsonNode content = version.getContent();
        if (content instanceof ObjectNode object) return object.deepCopy();
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Saved document content is not editable");
    }

    private void requireExpectedVersion(GeneratedDocument document, long expected) {
        if (document.getVersion() != expected) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Document changed; reload the latest version before editing");
        }
    }

    private void requireEditable(GeneratedDocument document) {
        if (!"GENERATED".equals(document.getState()) && !"DRAFT".equals(document.getState())
                && !"CHANGES_REQUESTED".equals(document.getState())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only draft documents can be edited");
        }
    }

    private GeneratedDocument requireDocument(UUID workspaceId, UUID documentId) {
        return documents.findByIdAndWorkspaceId(documentId, workspaceId).orElseThrow(DocumentEditorService::notFound);
    }

    private GeneratedDocumentVersion latestVersion(UUID documentId) {
        return versions.findTopByDocumentIdOrderByVersionNoDesc(documentId).orElseThrow(DocumentEditorService::notFound);
    }

    private String hash(JsonNode content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(mapper.writeValueAsBytes(content)));
        } catch (Exception ex) {
            throw new IllegalStateException("Could not hash edited document content", ex);
        }
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Document was not found");
    }
}
