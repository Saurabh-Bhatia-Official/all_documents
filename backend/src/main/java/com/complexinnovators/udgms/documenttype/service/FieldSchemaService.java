package com.complexinnovators.udgms.documenttype.service;

import com.complexinnovators.udgms.documenttype.entity.DocumentType;
import com.complexinnovators.udgms.documenttype.entity.DocumentTypeSchemaVersion;
import com.complexinnovators.udgms.documenttype.repository.DocumentTypeRepository;
import com.complexinnovators.udgms.documenttype.repository.DocumentTypeSchemaVersionRepository;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.workspace.repository.WorkspaceRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class FieldSchemaService {
    private final DocumentTypeRepository types;private final DocumentTypeSchemaVersionRepository versions;
    private final WorkspaceRepository workspaces;private final WorkspacePermissionService permissions;
    private final FieldSchemaValidator validator;private final ObjectMapper mapper;
    public FieldSchemaService(DocumentTypeRepository types,DocumentTypeSchemaVersionRepository versions,WorkspaceRepository workspaces,
            WorkspacePermissionService permissions,FieldSchemaValidator validator,ObjectMapper mapper){this.types=types;this.versions=versions;this.workspaces=workspaces;this.permissions=permissions;this.validator=validator;this.mapper=mapper;}
    @Transactional(readOnly=true) public Map<String,Object> get(UUID ws,UUID id,UUID user){permissions.require(ws,user,"doctype:read");return schema(required(ws,id));}
    @Transactional(readOnly=true) public JsonNode preview(UUID ws,UUID id,UUID user){permissions.require(ws,user,"doctype:read");DocumentType type=required(ws,id);ObjectNode out=mapper.createObjectNode();out.put("documentTypeId",type.getId().toString());out.put("schemaVersion",type.getSchemaVersion());out.set("fieldSchema",type.getFieldSchema());ArrayNode fields=mapper.createArrayNode();List<JsonNode> ordered=new ArrayList<>();type.getFieldSchema().path("fields").forEach(ordered::add);ordered.sort(Comparator.comparingInt(f->f.path("order").asInt(Integer.MAX_VALUE)));for(JsonNode f:ordered){ObjectNode preview=f.deepCopy();if(f.has("default"))preview.set("value",f.get("default"));fields.add(preview);}out.set("previewFields",fields);return out;}
    @Transactional(readOnly=true) public Map<String,Object> validate(UUID ws,UUID id,UUID user,JsonNode candidate){permissions.require(ws,user,"form:manage");required(ws,id);return result(candidate);}
    @Transactional public Map<String,Object> update(UUID ws,UUID id,UUID user,JsonNode candidate){permissions.require(ws,user,"form:manage");DocumentType type=required(ws,id);if(!"DRAFT".equals(type.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Only draft document types can change their schema");List<Map<String,Object>> errors=validator.validate(candidate);if(!errors.isEmpty())throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,errors.toString());JsonNode schema=candidate.deepCopy();if(schema.isObject())((ObjectNode)schema).remove("schemaVersion");type.replaceFieldSchema(schema);versions.save(new DocumentTypeSchemaVersion(type.getOrganizationId(),type.getId(),type.getSchemaVersion(),schema));return schema(type);}
    private Map<String,Object> result(JsonNode candidate){List<Map<String,Object>> errors=validator.validate(candidate);return Map.of("valid",errors.isEmpty(),"errors",errors);}
    private Map<String,Object> schema(DocumentType t){return Map.of("documentTypeId",t.getId(),"schemaVersion",t.getSchemaVersion(),"fieldSchema",t.getFieldSchema());}
    private DocumentType required(UUID ws,UUID id){UUID org=workspaces.findById(ws).orElseThrow(FieldSchemaService::missing).getOrganization().getId();return types.findByIdAndOrganizationId(id,org).orElseThrow(FieldSchemaService::missing);}
    private static ResponseStatusException missing(){return new ResponseStatusException(HttpStatus.NOT_FOUND,"Workspace or document type was not found");}
}
